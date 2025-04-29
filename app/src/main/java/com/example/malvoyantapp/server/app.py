

from flask import Flask, request
from flask_socketio import SocketIO, emit
import RPi.GPIO as GPIO
import time
import eventlet
import subprocess
import os
import socket
import threading
import requests
import json
import numpy as np
from collections import deque
from statistics import median, mean
from datetime import datetime
import sys
import traceback
import spidev
SPI_BUS = 0
SPI_DEVICE = 0
SPI_SPEED = 1000000  #
is_mpu_monitoring = False
last_mpu_data = None
MPU_SAMPLE_RATE = 0.1  # 10 Hz sampling rate
mpu_initialized = False
# Required for WebSocket compatibility
eventlet.monkey_patch()

# Initial startup delay to allow I2C bus to initialize properly
print("Starting up, waiting for system initialization...")
time.sleep(10)  # Wait 10 seconds before proceeding

# GPIO Setup
GPIO.setmode(GPIO.BCM)
GPIO.setwarnings(False)
TRIG, ECHO = 23, 24
GPIO.setup(TRIG, GPIO.OUT)
GPIO.setup(ECHO, GPIO.IN)
GPIO.output(TRIG, GPIO.LOW)
time.sleep(0.1)

# I2C address for MPU6050
I2C_ADDRESS = "68"  # MPU6050 I2C address in hexadecimal

# Flask-SocketIO Setup
app = Flask(__name__)
socketio = SocketIO(app, cors_allowed_origins="*", async_mode="eventlet")  # Uses eventlet for WebSockets

# Global Variables
active_clients = 0
is_measuring = False
wifi_monitoring = False
last_sent_state = None
last_sent_distance = None
last_wifi_data = None
BSSID_LIST_URL = "https://gist.githubusercontent.com/RahmaSoltani/6f7bb1fc9a945baea0d9390cdc4f0631/raw/"
BSSID_LIST_FILE = "wifi_bssids.json"
SCAN_INTERVAL = 0.5  # in seconds
known_bssids = []

# Advanced signal processing settings
WINDOW_SIZE = 3  # Window size for signal filtering
RSSI_WINDOW = 3 # history length for filters
MIN_SIGNAL_THRESHOLD = -85  # ignore weak signals
ALPHA = 1.5 # EMA smoothing factor (higher = more responsive to recent readings)
OUTLIER_THRESHOLD = 10  # dBm threshold for outlier detection
KALMAN_PROCESS_NOISE = 0.2  # Process noise for Kalman filter (lower = smoother)
KALMAN_MEASUREMENT_NOISE = 0.4 # Measurement noise (higher = less trust in measurements)

# Signal-to-distance model parameters
ENVIRONMENT_FACTORS = {
    "indoor_dense": {
        "reference_distance": 1.0,  # Distance in meters where reference power is measured
        "reference_power": -40,     # Power in dBm at reference distance
        "path_loss_exponent": 3.5,  # Path loss exponent (2.0 for free space, 3.0-5.0 for indoor)
        "wall_attenuation": 4.0,    # Additional loss per wall in dBm
        "std_dev": 3.0              # Standard deviation of shadow fading in dBm
    },
    "indoor_open": {
        "reference_distance": 1.0,
        "reference_power": -38,
        "path_loss_exponent": 2.7,
        "wall_attenuation": 2.0,
        "std_dev": 2.0
    },
    "outdoor": {
        "reference_distance": 1.0,
        "reference_power": -35,
        "path_loss_exponent": 2.0,
        "wall_attenuation": 0.0,
        "std_dev": 1.0
    }
}

# Default environment
ENVIRONMENT = "indoor_dense"

# Storage for device data and signal processing
rssi_history = {}
device_data = {}  # Store information about devices for tracking

def log_message(message):
    """Log messages with timestamp for debugging"""
    timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S.%f")[:-3]
    print(f"[{timestamp}] {message}")
    sys.stdout.flush()

def init_mpu():
    """Initialize MPU9250 sensor on SPI bus"""
    try:
        spi = spidev.SpiDev()
        spi.open(SPI_BUS, SPI_DEVICE)
        spi.max_speed_hz = SPI_SPEED
        spi.mode = 0b11  # MPU-9250 expects mode 3
       
        # Power management register - wake up the MPU
        spi.xfer2([0x6B, 0x00])  # PWR_MGMT_1, CLKSEL = 0 (internal oscillator)
        time.sleep(0.1)
       
        # Configure accelerometer range (Â±2g)
        spi.xfer2([0x1C, 0x00])  # ACCEL_CONFIG register, AFS_SEL = 0
       
        # Configure gyroscope range (Â±250 degrees/s)
        spi.xfer2([0x1B, 0x00])  # GYRO_CONFIG register, FS_SEL = 0
       
        spi.close()
        log_message("âœ… MPU initialized successfully")
        return True
    except Exception as e:
        log_message(f"â Œ MPU initialization failed: {e}")
        return False

def read_mpu_data():
    """Read accelerometer and gyroscope data from MPU9250"""
    try:
        spi = spidev.SpiDev()
        spi.open(SPI_BUS, SPI_DEVICE)
        spi.max_speed_hz = SPI_SPEED
        spi.mode = 0b11
       
        # Read accelerometer data (6 bytes)
        accel_data = []
        for reg in range(0x3B, 0x41):  # ACCEL_XOUT_H to ACCEL_ZOUT_L
            data = spi.xfer2([reg | 0x80, 0x00])  # Set read bit (0x80)
            accel_data.append(data[1])
       
        # Read gyroscope data (6 bytes)
        gyro_data = []
        for reg in range(0x43, 0x49):  # GYRO_XOUT_H to GYRO_ZOUT_L
            data = spi.xfer2([reg | 0x80, 0x00])  # Set read bit (0x80)
            gyro_data.append(data[1])
       
        spi.close()
       
        # Combine bytes to get signed 16-bit values
        accel_x = (accel_data[0] << 8) | accel_data[1]
        accel_y = (accel_data[2] << 8) | accel_data[3]
        accel_z = (accel_data[4] << 8) | accel_data[5]
       
        gyro_x = (gyro_data[0] << 8) | gyro_data[1]
        gyro_y = (gyro_data[2] << 8) | gyro_data[3]
        gyro_z = (gyro_data[4] << 8) | gyro_data[5]
       
        # Handle negative values (two's complement)
        for value in [accel_x, accel_y, accel_z, gyro_x, gyro_y, gyro_z]:
            if value >= 0x8000:
                value -= 0x10000
       
        # Convert to physical units (g for accelerometer, degrees/s for gyroscope)
        accel_factor = 2.0 / 32768.0  # Â±2g range
        gyro_factor = 250.0 / 32768.0  # Â±250 degrees/s range
       
        return {
            "accel": {
                "x": round(accel_x * accel_factor, 3),
                "y": round(accel_y * accel_factor, 3),
                "z": round(accel_z * accel_factor, 3)
            },
            "gyro": {
                "x": round(gyro_x * gyro_factor, 3),
                "y": round(gyro_y * gyro_factor, 3),
                "z": round(gyro_z * gyro_factor, 3)
            },
            "timestamp": time.time()
        }
    except Exception as e:
        log_message(f"â Œ Error reading MPU data: {e}")
        return None

def get_ip():
    """Get the primary IP address of this device"""
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    try:
        # Doesn't need to be reachable
        s.connect(('10.255.255.255', 1))
        IP = s.getsockname()[0]
    except Exception:
        IP = '127.0.0.1'
    finally:
        s.close()
    return IP

def broadcast_presence():
    """Broadcast presence on UDP port 5555"""
    server = socket.socket(socket.AF_INET, socket.SOCK_DGRAM, socket.IPPROTO_UDP)
    server.setsockopt(socket.SOL_SOCKET, socket.SO_BROADCAST, 1)
    server.settimeout(0.2)
   
    # Get device hostname
    hostname = socket.gethostname()
   
    # Get IP address
    ip_address = get_ip()
    message = f"RaspberryPi:{hostname}:{ip_address}"
   
    log_message(f"Broadcasting as {hostname} with IP {ip_address}")
   
    while True:
        if active_clients == 0:  # Only broadcast when there are no active clients
            server.sendto(message.encode(), ('<broadcast>', 5555))
            log_message(f"Broadcasting presence message: {message}")
        time.sleep(1)

import spidev
import time

SPI_BUS = 0        # SPI0
SPI_DEVICE = 0     # CE0
SPI_SPEED = 1000000  # 1 MHz is usually safe

def log_message(msg):
    print(msg)

def check_mpu():
    """Check if MPU-9250 is detected on SPI bus"""
    try:
        spi = spidev.SpiDev()
        spi.open(SPI_BUS, SPI_DEVICE)
        spi.max_speed_hz = SPI_SPEED
        spi.mode = 0b11  # MPU-9250 expects mode 3

        who_am_i_reg = 0x75 | 0x80  # Read operation
        response = spi.xfer2([who_am_i_reg, 0x00])

        spi.close()

        if len(response) >= 2 and response[1] in [0x68, 0x70, 0x71, 0x73]:
            log_message(f"Ã¢Å“â€¦ MPU detected! WHO_AM_I = 0x{response[1]:02X}")
            return "OK"
        else:
            log_message(f"Ã¢ Å’ MPU not detected. Response: {response}")
            return "NOT DETECTED"
    except Exception as e:
        log_message(f"Ã°Å¸â€™Â¥ ERROR: {e}")
        return "ERROR"
def mpu_monitor():
    """Background task to continuously read MPU data and emit it via WebSocket."""
    global is_mpu_monitoring, last_mpu_data, mpu_initialized
   
    log_message("MPU monitoring thread started")
   
    if not mpu_initialized:
        mpu_initialized = init_mpu()
        if not mpu_initialized:
            log_message("â Œ Failed to initialize MPU, monitoring thread stopping")
            is_mpu_monitoring = False
            return
           
    while is_mpu_monitoring:
        try:
            mpu_data = read_mpu_data()
            if mpu_data:
                # Apply a low-pass filter to reduce noise
                if last_mpu_data:
                    alpha = 0.2  # Smoothing factor
                    for sensor_type in ["accel", "gyro"]:
                        for axis in ["x", "y", "z"]:
                            mpu_data[sensor_type][axis] = alpha * mpu_data[sensor_type][axis] + \
                                                         (1 - alpha) * last_mpu_data[sensor_type][axis]
               
                last_mpu_data = mpu_data
                log_message(f"Sending MPU data: {mpu_data['accel']}, {mpu_data['gyro']}")
                socketio.emit('mpu_data', {'mpu': mpu_data})
        except Exception as e:
            log_message(f"Error in mpu_monitor(): {e}")
       
        eventlet.sleep(MPU_SAMPLE_RATE)
   
    log_message("MPU monitoring thread stopped")
def get_battery_level():
    """Get the current battery level (placeholder)"""
    try:
        # This is a placeholder - implement actual battery reading logic if available
        # If you have a battery monitoring circuit, read from it here
        return "100%"
    except Exception as e:
        log_message(f"Error reading battery: {e}")
        return "UNKNOWN"

def get_current_state(current_distance):
    """Get the current state of the system"""
    battery_level = get_battery_level()
   
    ultrasonic_status = "OK" if current_distance != -1 else "EN PANNE"
   
    mpu_status = check_mpu()
    system_status = "en service" if ultrasonic_status == "OK" and mpu_status == "OK" else "en panne"
   
    return {
        "battery": battery_level,
        "mpu_status": mpu_status,
        "status": system_status,
        "ultrasonic_status": ultrasonic_status
    }

class KalmanFilter:
    """
    Implements a simple 1D Kalman filter for RSSI smoothing
    """
    def __init__(self, process_noise=0.008, measurement_noise=2.0, initial_value=-70):
        self.q = process_noise  # Process noise
        self.r = measurement_noise  # Measurement noise
        self.x = initial_value  # Initial state
        self.p = 1.0  # Initial covariance
        self.k = 0.0  # Kalman gain
       
    def update(self, measurement):
        # Prediction
        p_pred = self.p + self.q
       
        # Update
        self.k = p_pred / (p_pred + self.r)
        self.x = self.x + self.k * (measurement - self.x)
        self.p = (1 - self.k) * p_pred
       
        return self.x

def apply_signal_processing(rssi_history, new_rssi, device_data):
    """
    Apply advanced signal processing to RSSI values
    """
    # Check if the new reading is an outlier
    if len(rssi_history) > 0:
        mean_rssi = np.mean(rssi_history)
        if abs(new_rssi - mean_rssi) > OUTLIER_THRESHOLD:
            log_message(f"Outlier detected: {new_rssi} dBm (mean: {mean_rssi:.1f})")
            # Use a less extreme value instead of the outlier
            new_rssi = mean_rssi + np.sign(new_rssi - mean_rssi) * OUTLIER_THRESHOLD
   
    # Add the new value to the history
    rssi_history.append(new_rssi)
   
    # Apply Kalman filter if we have a filter object
    if 'kalman' not in device_data:
        device_data['kalman'] = KalmanFilter(
            process_noise=KALMAN_PROCESS_NOISE,
            measurement_noise=KALMAN_MEASUREMENT_NOISE,
            initial_value=new_rssi
        )
   
    kalman_rssi = device_data['kalman'].update(new_rssi)
   
    # Also calculate exponential moving average for comparison
    if 'ema' not in device_data:
        device_data['ema'] = new_rssi
    else:
        device_data['ema'] = ALPHA * new_rssi + (1 - ALPHA) * device_data['ema']
   
    # Store the processed values
    device_data['kalman_value'] = kalman_rssi
    device_data['ema_value'] = device_data['ema']
   
    # Return the filtered RSSI (using Kalman, which usually performs best)
    return kalman_rssi

def update_bssid_list():
    """Update the list of known WiFi BSSIDs from remote URL or local file"""
    global known_bssids, rssi_history, device_data
   
    try:
        log_message("Loading BSSID list...")
        response = requests.get(BSSID_LIST_URL, timeout=5)
        if response.status_code == 200:
            bssid_data = response.json()
            bssid_list = bssid_data.get("bssid", [])
            if bssid_list:
                with open(BSSID_LIST_FILE, "w") as file:
                    json.dump(bssid_list, file)
                log_message(f"Ã¢Å“â€¦ BSSID list updated from URL! Found {len(bssid_list)} BSSIDs.")
                known_bssids = bssid_list
               
                # Initialize tracking data for each BSSID
                for bssid in known_bssids:
                    bssid_upper = bssid.strip().upper()
                    # Initialize rssi history
                    rssi_history[bssid_upper] = deque(maxlen=RSSI_WINDOW)
                    # Initialize device data
                    device_data[bssid_upper] = {
                        'rssi_history': deque(maxlen=WINDOW_SIZE),
                        'last_seen': 0,
                        'stability': 0
                    }
                return bssid_list
        log_message("Ã¢Å¡ Ã¯Â¸ Warning: No BSSIDs found in URL response.")
    except requests.RequestException as e:
        log_message(f"Ã¢ Å’ Failed to fetch BSSID list: {str(e)}. Using cached version if available.")
    except Exception as e:
        log_message(f"Ã¢ Å’ Unexpected error updating BSSID list: {str(e)}")
   
    return load_local_bssid_list()

def load_local_bssid_list():
    """Load BSSIDs from local file if available"""
    global known_bssids, rssi_history, device_data
   
    try:
        if os.path.exists(BSSID_LIST_FILE):
            with open(BSSID_LIST_FILE, "r") as file:
                bssid_list = json.load(file)
                log_message(f"Ã°Å¸â€œâ€ž Loaded {len(bssid_list)} BSSIDs from local file.")
               
                known_bssids = bssid_list
                # Initialize tracking data for each BSSID
                for bssid in known_bssids:
                    bssid_upper = bssid.strip().upper()
                    # Initialize rssi history
                    rssi_history[bssid_upper] = deque(maxlen=RSSI_WINDOW)
                    # Initialize device data
                    device_data[bssid_upper] = {
                        'rssi_history': deque(maxlen=WINDOW_SIZE),
                        'last_seen': 0,
                        'stability': 0
                    }
                return bssid_list
        log_message("Ã¢ Å’ No local BSSID file found!")
    except json.JSONDecodeError:
        log_message("Ã¢ Å’ Error: Local BSSID file contains invalid JSON.")
    except Exception as e:
        log_message(f"Ã¢ Å’ Unexpected error loading local BSSID list: {str(e)}")
   
    return []

def estimate_distance(rssi, environment=ENVIRONMENT):
    """
    Improved distance estimation using a more sophisticated path loss model
    """
    try:
        # Get environment parameters
        params = ENVIRONMENT_FACTORS[environment]
        ref_power = params["reference_power"]
        ref_dist = params["reference_distance"]
        path_loss = params["path_loss_exponent"]
       
        # Calculate distance using the log-distance path loss model
        if rssi == 0:
            return -1
           
        # Calculate the power ratio
        power_ratio = ref_power - rssi
       
        # Convert to distance
        distance = ref_dist * (10 ** (power_ratio / (10 * path_loss)))
       
        # Apply non-linear correction for very close distances
        if distance < 0.5:
            # Apply gentle curve adjustment for very close readings
            distance = max(0.1, 0.5 * distance + 0.25)
       
        return round(distance, 2)
    except Exception as e:
        log_message(f"Ã¢ Å’ Error estimating distance: {str(e)}")
        return -1

def fast_scan_wifi():
    """
    Fast WiFi scanning using optimized system calls
    """
    try:
        # Try using the faster 'iw' command if available (Linux)
        if os.path.exists("/sbin/iw"):
            output = subprocess.check_output(
                ["sudo", "iw", "dev", "wlan0", "scan"],
                stderr=subprocess.STDOUT,
                timeout=2  # Short timeout for faster response
            ).decode('utf-8', errors='ignore')
        else:
            # Fall back to iwlist
            output = subprocess.check_output(
                ["sudo", "iwlist", "wlan0", "scan"],
                stderr=subprocess.STDOUT,
                timeout=2
            ).decode('utf-8', errors='ignore')
       
        # Process the output to extract BSSID and signal strength
        bssids = []
        current_bssid = None
        current_signal = None
       
        for line in output.splitlines():
            line = line.strip()
           
            # Look for BSSID (MAC address)
            if "BSS " in line and "(" in line:
                # iw format: BSS xx:xx:xx:xx:xx:xx(on wlan0)
                current_bssid = line.split("BSS ")[1].split("(")[0].strip().upper()
            elif "Address:" in line:
                # iwlist format: Cell xx - Address: xx:xx:xx:xx:xx:xx
                current_bssid = line.split("Address:")[1].strip().upper()
               
            # Look for signal strength
            if "signal:" in line and "dBm" in line:
                # iw format: signal: -xx.xx dBm
                try:
                    current_signal = float(line.split("signal:")[1].split("dBm")[0].strip())
                    if current_bssid:
                        bssids.append((current_bssid, current_signal))
                        current_bssid = None
                except ValueError:
                    pass
            elif "Signal level=" in line:
                # iwlist format: Quality=xx/xx  Signal level=-xx dBm
                try:
                    current_signal = float(line.split("Signal level=")[1].split(" ")[0])
                    if current_bssid:
                        bssids.append((current_bssid, current_signal))
                        current_bssid = None
                except ValueError:
                    pass
       
        return bssids
    except subprocess.TimeoutExpired:
        log_message("Ã¢Å¡ Ã¯Â¸ WiFi scan timed out - using previous readings")
        return []
    except Exception as e:
        log_message(f"Ã¢ Å’ Error in fast_scan_wifi: {str(e)}")
       
        # If on Windows or for testing
        if sys.platform == "win32" or not os.path.exists("/sbin/iw"):
            log_message("Ã¢Å¡ Ã¯Â¸ Test mode: Generating mock WiFi scan data")
            import random
            # Generate slightly varied mock data for testing
            return [
                ("AA:BB:CC:DD:EE:FF", -35 + random.uniform(-2, 2)),
                ("11:22:33:44:55:66", -65 + random.uniform(-3, 3)),
                ("AA:11:BB:22:CC:33", -80 + random.uniform(-1, 1))
            ]
        return []

def scan_wifi():
    """Scan for WiFi networks and return data for known BSSIDs"""
    global known_bssids, device_data, rssi_history
   
    scan_count = 0
   
    if not known_bssids:
        log_message("No known BSSIDs to scan for.")
        return []
   
    # Get all available BSSIDs
    all_bssids = fast_scan_wifi()
   
    # Filter for only known BSSIDs
    known_bssids_set = {b.strip().upper() for b in known_bssids}
   
    detected = []
   
    try:
        scan_count += 1
       
        for bssid, rssi in all_bssids:
            if bssid in known_bssids_set and rssi > MIN_SIGNAL_THRESHOLD:
                try:
                    # Update device data
                    if bssid not in device_data:
                        device_data[bssid] = {
                            'rssi_history': deque(maxlen=WINDOW_SIZE),
                            'last_seen': scan_count,
                            'stability': 0
                        }
                   
                    device = device_data[bssid]
                    device['last_seen'] = scan_count
                   
                    # Apply signal processing
                    filtered_rssi = apply_signal_processing(device['rssi_history'], rssi, device)
                   
                    # Calculate stability metric (0-100%)
                    if len(device['rssi_history']) >= 3:
                        std_dev = np.std(list(device['rssi_history']))
                        # Lower std_dev means higher stability
                        device['stability'] = min(100, max(0, 100 - std_dev * 10))
                   
                    # Calculate distance using the filtered RSSI
                    distance = estimate_distance(filtered_rssi, ENVIRONMENT)
                   
                    # Format result
                    detected.append({
                        "bssid": bssid,
                        "rssi": round(rssi, 2),
                        "filtered_rssi": round(filtered_rssi, 1),
                        "distance": distance,
                        "stability": round(device['stability'], 1)
                    })
                   
                    # Log result
                    stability_str = f"{device['stability']:.1f}%"
                    log_message(f"Ã°Å¸â€œÂ¡ BSSID: {bssid[:8]}... | Raw: {rssi} dBm | Filtered: {filtered_rssi:.1f} dBm | Distance: {distance} m | Stability: {stability_str}")
               
                except Exception as e:
                    log_message(f"Ã¢ Å’ Error processing BSSID {bssid}: {str(e)}")
       
        # Sort by distance (closest first)
        detected.sort(key=lambda x: x["distance"])
        return detected
    except Exception as e:
        log_message(f"Ã¢ Å’ Error in scan_wifi: {str(e)}")
        traceback.print_exc()
        return []

def wifi_monitor():
    """Background task to continuously scan and emit WiFi data."""
    global wifi_monitoring, last_wifi_data

    log_message("WiFi monitoring thread started")
    while wifi_monitoring:
        try:
            wifi_data = scan_wifi()
            if wifi_data:
                last_wifi_data = wifi_data
                log_message(f"Sending WiFi data: {len(wifi_data)} devices")
                socketio.emit('wifi_data', {'wifi_devices': wifi_data})
        except Exception as e:
            log_message(f"Error in wifi_monitor(): {e}")
       
        eventlet.sleep(SCAN_INTERVAL)
   
    log_message("WiFi monitoring thread stopped")

def measure_distance():
    """Continuously measures distance and emits updates via WebSocket."""
    global is_measuring, last_sent_state, last_sent_distance
   
    while is_measuring:
        try:
            GPIO.output(TRIG, False)
            time.sleep(0.1)
            GPIO.output(TRIG, True)
            time.sleep(0.00001)
            GPIO.output(TRIG, GPIO.LOW)
            pulse_start, pulse_end = None, None
            timeout = time.time() + 2  
           
            # Wait for Echo response
            while GPIO.input(ECHO) == 0 and time.time() < timeout:
                pulse_start = time.time()
            while GPIO.input(ECHO) == 1 and time.time() < timeout:
                pulse_end = time.time()
           
            # Calculate distance
            current_distance = -1
            if pulse_start and pulse_end:
                pulse_duration = pulse_end - pulse_start
                current_distance = round((pulse_duration * 34300) / 2, 2)
           
            # Get current state
            current_state = get_current_state(current_distance)
       
            # Emit distance update only if the value changes
            if current_distance != last_sent_distance:
                last_sent_distance = current_distance
                log_message(f"Sending distance update: {current_distance} cm")
                socketio.emit('distance_update', {'distance': current_distance})
           
            # Emit state update only if the value changes
            if current_state != last_sent_state:
                last_sent_state = current_state
                log_message(f"Sending state update: {current_state}")
                socketio.emit('state_update', current_state)
        except Exception as e:
            log_message(f"Error in measure_distance(): {e}")
            # Reset state in case of error
            last_sent_distance = -1
            socketio.emit('distance_update', {'distance': -1})
           
        eventlet.sleep(0.1)  # Non-blocking sleep for real-time updates

@socketio.on('connect')
def handle_connect():
    global active_clients, is_measuring, wifi_monitoring, is_mpu_monitoring
    active_clients += 1
   
    # Start measurement if this is the first client
    if active_clients == 1:
        is_measuring = True
        socketio.start_background_task(measure_distance)
       
        # Also start WiFi monitoring if needed
        if not wifi_monitoring:
            wifi_monitoring = True
            # Load BSSID list if not already loaded
            if not known_bssids:
                update_bssid_list()
            # Start WiFi monitoring thread
            socketio.start_background_task(wifi_monitor)
            log_message("WiFi monitoring started")
           
        # Start MPU monitoring
        if not is_mpu_monitoring:
            is_mpu_monitoring = True
            socketio.start_background_task(mpu_monitor)
            log_message("MPU monitoring started")
   
    # Send initial state on connection
    current_distance = -1 if last_sent_distance is None else last_sent_distance
    current_state = get_current_state(current_distance)
    socketio.emit('state_update', current_state, room=request.sid)
   
    # Also send the initial distance
    socketio.emit('distance_update', {'distance': current_distance}, room=request.sid)
   
    # Send WiFi data if available
    if last_wifi_data:
        socketio.emit('wifi_data', {'wifi_devices': last_wifi_data}, room=request.sid)
       
    # Send MPU data if available
    if last_mpu_data:
        socketio.emit('mpu_data', {'mpu': last_mpu_data}, room=request.sid)

    log_message(f"Client connected. Active clients: {active_clients}")


@socketio.on('disconnect')
def handle_disconnect():
    global active_clients, is_measuring, wifi_monitoring, is_mpu_monitoring
    active_clients -= 1
    if active_clients <= 0:
        active_clients = 0  # Ensure it doesn't go negative
        is_measuring = False
        wifi_monitoring = False
        is_mpu_monitoring = False
    log_message(f"Client disconnected. Active clients: {active_clients}")

@socketio.on('mpu_request')
def handle_mpu_request():
    """Handle explicit MPU data requests from clients"""
    global is_mpu_monitoring, last_mpu_data
   
    try:
        # Start MPU monitoring if it's not already running
        if not is_mpu_monitoring:
            is_mpu_monitoring = True
            # Initialize MPU if not already done
            if not mpu_initialized:
                init_mpu()
            # Start MPU monitoring thread
            socketio.start_background_task(mpu_monitor)
            log_message("MPU monitoring started")
       
        # Get current MPU data or read if none available
        current_mpu_data = last_mpu_data if last_mpu_data else read_mpu_data()
       
        # Emit MPU data to client
        if current_mpu_data:
            socketio.emit('mpu_data', {'mpu': current_mpu_data}, room=request.sid)
        else:
            socketio.emit('mpu_data', {'error': 'Failed to read MPU data'}, room=request.sid)
       
        # Log the event
        log_message(f"MPU data requested and sent to client")
   
    except Exception as e:
        log_message(f"Error in handle_mpu_request: {e}")
        socketio.emit('mpu_data', {'error': 'Internal server error'}, room=request.sid)

@app.route('/api/mpu_data')
def api_mpu_data():
    """HTTP endpoint for MPU data"""
    try:
        mpu_data = read_mpu_data() if not last_mpu_data else last_mpu_data
        if mpu_data:
            return {
                "status": "ok",
                "data": mpu_data
            }
        else:
            return {
                "status": "error",
                "message": "No MPU data available"
            }, 404
    except Exception as e:
        log_message(f"â Œ Error in API MPU data: {str(e)}")
        return {
            "status": "error",
            "message": str(e)
        }, 500

@socketio.on('request_state')
def handle_request_state():
    """Handle explicit state requests from clients"""
    global last_sent_distance
    current_distance = -1 if last_sent_distance is None else last_sent_distance
    current_state = get_current_state(current_distance)
    socketio.emit('state_update', current_state, room=request.sid)
    log_message(f"State requested and sent to client")

@socketio.on('request_distance')
def handle_request_distance():
    """Handle explicit distance requests from clients"""
    global last_sent_distance
   
    try:
        # Get current distance
        current_distance = -1 if last_sent_distance is None else last_sent_distance
       
        # Send to client
        socketio.emit('distance_update', {'distance': current_distance}, room=request.sid)
        log_message(f"Distance requested and sent to client: {current_distance} cm")
   
    except Exception as e:
        log_message(f"Error in handle_request_distance: {e}")
        socketio.emit('distance_update', {'distance': -1}, room=request.sid)
        log_message("Error occurred, sent default distance to client.")

@socketio.on('wifi_request')
def handle_wifi_request():
    """Handle explicit WiFi data requests from clients"""
    global wifi_monitoring, last_wifi_data
   
    try:
        # Start WiFi monitoring if it's not already running
        if not wifi_monitoring:
            wifi_monitoring = True
            # Load BSSID list if not already loaded
            if not known_bssids:
                update_bssid_list()
            # Start WiFi monitoring thread
            socketio.start_background_task(wifi_monitor)
            log_message("WiFi monitoring started")
       
        # Get current WiFi data or scan if none available
        current_wifi_data = last_wifi_data if last_wifi_data else scan_wifi()
       
        # Emit WiFi data to client
        socketio.emit('wifi_data', {'wifi_devices': current_wifi_data}, room=request.sid)
       
        # Log the event
        log_message(f"WiFi data requested and sent to client: {len(current_wifi_data)} devices")
   
    except Exception as e:
        log_message(f"Error in handle_wifi_request: {e}")
        socketio.emit('wifi_data', {'wifi_devices': []}, room=request.sid)
        log_message("Error occurred, sent empty WiFi data to client.")

@socketio.on('set_environment')
def handle_set_environment(data):
    """Handle environment setting change for WiFi distance calculations"""
    global ENVIRONMENT
   
    try:
        new_env = data.get('environment')
        if new_env in ENVIRONMENT_FACTORS:
            ENVIRONMENT = new_env
            log_message(f"Ã°Å¸â€ Â§ Environment changed to {ENVIRONMENT}")
            # Confirm the change to the client
            socketio.emit('environment_updated', {
                'status': 'success',
                'environment': ENVIRONMENT
            }, room=request.sid)
        else:
            valid_envs = list(ENVIRONMENT_FACTORS.keys())
            log_message(f"Ã¢ Å’ Invalid environment requested: {new_env}")
            socketio.emit('environment_updated', {
                'status': 'error',
                'message': f"Invalid environment. Valid options are: {valid_envs}",
                'current_environment': ENVIRONMENT
            }, room=request.sid)
   
    except Exception as e:
        log_message(f"Ã¢ Å’ Error in handle_set_environment: {str(e)}")
        socketio.emit('environment_updated', {
            'status': 'error',
            'message': 'Internal server error',
'current_environment': ENVIRONMENT
        }, room=request.sid)
   
    except Exception as e:
        log_message(f"Ã¢ Å’ Error in handle_set_environment: {str(e)}")
        socketio.emit('environment_updated', {
            'status': 'error',
            'message': 'Internal server error',
            'current_environment': ENVIRONMENT
        }, room=request.sid)

@socketio.on('update_bssids')
def handle_update_bssids():
    """Handle request to update BSSID list"""
    try:
        bssid_list = update_bssid_list()
        socketio.emit('bssids_updated', {
            'status': 'success',
            'count': len(bssid_list)
        }, room=request.sid)
        log_message(f"Ã°Å¸â€œÂ¡ BSSID list updated with {len(bssid_list)} entries")
    except Exception as e:
        log_message(f"Ã¢ Å’ Error updating BSSIDs: {str(e)}")
        socketio.emit('bssids_updated', {
            'status': 'error',
            'message': 'Failed to update BSSID list'
        }, room=request.sid)

@app.route('/')
def index():
    """Serve a simple plain text status page for the API"""
    ip = get_ip()
    return f"""Raspberry Pi Sensor API
   
Server is running. Use WebSocket connections for real-time data.
Connect to: ws://{ip}:5000/socket.io/

Available Events:
- request_state - Get the current system state
- request_distance - Get the current ultrasonic sensor distance
- wifi_request - Get WiFi device data
- set_environment - Change the environment profile for WiFi calculations
- update_bssids - Update the BSSID list from remote source
"""

@app.route('/api/status')
def status():
    """Simple status endpoint for health checks"""
    current_distance = -1 if last_sent_distance is None else last_sent_distance
    current_state = get_current_state(current_distance)
   
    # Add MPU status
    mpu_status = "OK" if mpu_initialized else "NOT INITIALIZED"
    if last_mpu_data:
        mpu_status = "ACTIVE"
   
    return {
        "status": "ok",
        "uptime": int(time.time() - start_time),
        "clients": active_clients,
        "system_state": current_state,
        "mpu_status": mpu_status
    }

@app.route('/api/wifi_scan')
def api_wifi_scan():
    """HTTP endpoint for WiFi scan data"""
    try:
        wifi_data = scan_wifi()
        return {
            "status": "ok",
            "count": len(wifi_data),
            "devices": wifi_data
        }
    except Exception as e:
        log_message(f"Ã¢ Å’ Error in API WiFi scan: {str(e)}")
        return {
            "status": "error",
            "message": str(e)
        }, 500

def cleanup():
    """Clean up GPIO and other resources on shutdown"""
    log_message("Cleaning up resources...")
    GPIO.cleanup()
    log_message("Shutdown complete")

if __name__ == '__main__':
    try:
        # Record start time for uptime calculation
        start_time = time.time()
       
        # Start the presence broadcast in a background thread
        threading.Thread(target=broadcast_presence, daemon=True).start()
       
        # Load the BSSID list at startup
        update_bssid_list()
       
        # Get the IP address for display
        ip = get_ip()
        log_message(f"Ã°Å¸Å¡â‚¬ Server starting on http://{ip}:5000")
        log_message(f"WebSocket available at ws://{ip}:5000/socket.io/")
       
        # Start the server
        socketio.run(app, host='0.0.0.0', port=5000, debug=False)
    except KeyboardInterrupt:
        log_message("Server shutdown requested...")
    except Exception as e:
        log_message(f"Ã¢ Å’ Fatal error: {str(e)}")
        traceback.print_exc()
    finally:
        cleanup()




