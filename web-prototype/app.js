// ==========================================
// SmartPark PK - Frontend Logic & State Store
// ==========================================

// --- App State Store ---
const AppState = {
  activeScreen: 'splash',
  walletBalance: 1250,
  isVip: false,
  vehicles: [
    { name: 'White Corolla', plate: 'LEA-1234', isDefault: true },
    { name: 'Blue Honda CD70', plate: 'KBL-5678', isDefault: false },
    { name: 'Black Sportage', plate: 'ICT-9012', isDefault: false }
  ],
  bookings: [
    { id: '#SP-7712', location: 'Dolmen Mall Clifton P1', slot: 'B-12', date: 'Tomorrow, 25 Oct', time: '10:00 AM - 12:00 PM', price: 150, status: 'upcoming' },
    { id: '#SP-6590', location: 'Lucky One Mall - P2', slot: 'C-04', date: 'Oct 24, 2023', time: '02:30 PM - 05:45 PM', price: 350, status: 'completed' },
    { id: '#SP-3261', location: 'Dolmen Mall Clifton P1', slot: 'B-12', date: 'Oct 21, 2023', time: '02:30 PM - 04:30 PM', price: 150, status: 'cancelled' }
  ],
  bookingSession: {
    location: 'Centaurus Mall P1',
    address: 'Jinnah Avenue, F-8, Islamabad',
    startTime: '14:00',
    endTime: '16:00',
    duration: 2.0,
    price: 200,
    zone: 'Civilian A',
    slot: null,
    vehicleType: 'car'
  },
  timerInterval: null,
  timerSeconds: 7200, // 2 Hours
  gateOpen: false
};

// --- Screen Configs for Sidebar Navigator ---
const SCREENS_LIST = [
  { id: 'splash', name: 'Splash Screen' },
  { id: 'onboard1', name: 'Onboarding 1 (Find)' },
  { id: 'onboard2', name: 'Onboarding 2 (Reserve)' },
  { id: 'onboard3', name: 'Onboarding 3 (Pay)' },
  { id: 'login', name: 'Phone Login' },
  { id: 'otp', name: 'OTP Verification' },
  { id: 'location_permission', name: 'Location Permission' },
  { id: 'vehicle_type', name: 'Vehicle Type' },
  { id: 'home_map', name: 'Home Map' },
  { id: 'search_dest', name: 'Search Destination' },
  { id: 'parking_listing', name: 'Parking Listings' },
  { id: 'parking_detail', name: 'Parking Detail' },
  { id: 'booking_duration', name: 'Booking Duration' },
  { id: 'zone_selection', name: 'Zone Selection' },
  { id: 'slot_selection', name: 'Slot Selection' },
  { id: 'booking_summary', name: 'Booking Summary' },
  { id: 'payment_method', name: 'Payment Method' },
  { id: 'payment_success', name: 'Payment Success' },
  { id: 'qr_pass', name: 'QR Entry Pass' },
  { id: 'gate_entry', name: 'Gate Entry Opened' },
  { id: 'route_to_slot', name: 'Indoor Route Map' },
  { id: 'active_timer', name: 'Active Timer' },
  { id: 'wallet', name: 'Wallet Tab' },
  { id: 'bookings_history', name: 'Bookings History' },
  { id: 'profile', name: 'Profile Tab' },
  { id: 'manage_vehicles', name: 'Manage Fleet' },
  { id: 'add_vehicle', name: 'Add Vehicle' }
];

// --- Initialization ---
document.addEventListener('DOMContentLoaded', () => {
  renderQuickJumps();
  updateStateInspector();
  updateTimeDisplay();
  setInterval(updateTimeDisplay, 60000); // Update clock every minute
  
  // Auto transition splash screen to onboarding 1 after 2 seconds
  setTimeout(() => {
    if (AppState.activeScreen === 'splash') {
      navigateTo('onboard1');
    }
  }, 2000);
});

// --- Dynamic Clock Display ---
function updateTimeDisplay() {
  const now = new Date();
  let hours = now.getHours();
  let minutes = now.getMinutes();
  hours = hours < 10 ? '0' + hours : hours;
  minutes = minutes < 10 ? '0' + minutes : minutes;
  document.getElementById('phoneTime').textContent = `${hours}:${minutes}`;
}

// --- Sidebar Quick Jump Render ---
function renderQuickJumps() {
  const container = document.getElementById('screenJumps');
  container.innerHTML = '';
  SCREENS_LIST.forEach(scr => {
    const btn = document.createElement('button');
    btn.className = `nav-screen-btn ${AppState.activeScreen === scr.id ? 'active' : ''}`;
    btn.onclick = () => navigateTo(scr.id);
    btn.innerHTML = `
      <span>${scr.name}</span>
      <span class="id-badge">${scr.id}</span>
    `;
    btn.id = `jump_btn_${scr.id}`;
    container.appendChild(btn);
  });
}

// --- Navigation Router ---
function navigateTo(screenId) {
  // Clear any existing active timer interval if switching away from active timer
  if (screenId !== 'active_timer' && AppState.activeScreen === 'active_timer') {
    // don't kill timer completely so it runs in background, but clear animation interval
  }

  AppState.activeScreen = screenId;
  
  // Hide all screens, show active screen
  const screens = document.querySelectorAll('.screen');
  screens.forEach(s => s.classList.remove('active'));
  
  const targetScreen = document.getElementById(`scr_${screenId}`);
  if (targetScreen) {
    targetScreen.classList.add('active');
  }

  // Handle Bottom Navigation visibility (only show on core tabs)
  const bottomNav = document.getElementById('appBottomNav');
  const coreTabs = ['home_map', 'bookings_history', 'wallet', 'profile'];
  if (coreTabs.includes(screenId)) {
    bottomNav.style.display = 'flex';
    // Highlight active nav item
    const navItems = bottomNav.querySelectorAll('.app-nav-item');
    navItems.forEach(item => item.classList.remove('active'));
    
    let tabIndex = 0;
    if (screenId === 'bookings_history') tabIndex = 1;
    if (screenId === 'wallet') tabIndex = 2;
    if (screenId === 'profile') tabIndex = 3;
    navItems[tabIndex].classList.add('active');
  } else {
    bottomNav.style.display = 'none';
  }

  // Update State Inspector & Quick Jump styling
  updateStateInspector();
  
  const allJumpButtons = document.querySelectorAll('.nav-screen-btn');
  allJumpButtons.forEach(btn => btn.classList.remove('active'));
  const activeJumpBtn = document.getElementById(`jump_btn_${screenId}`);
  if (activeJumpBtn) {
    activeJumpBtn.classList.add('active');
    activeJumpBtn.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
  }

  // Update Architecture Nodes
  updateArchitectureNodes(screenId);

  // Custom Screen Load Hooks
  if (screenId === 'parking_listing') {
    renderParkingListings();
  }
  if (screenId === 'manage_vehicles') {
    renderVehiclesFleet();
  }
  if (screenId === 'bookings_history') {
    renderBookingsHistory('upcoming');
  }
  if (screenId === 'active_timer') {
    startActiveSessionTimer();
  }
}

// --- Bottom Tab Navigation ---
function handleNavTab(screenId, btnElement) {
  navigateTo(screenId);
}

// --- State Inspector Updater ---
function updateStateInspector() {
  document.getElementById('stateActiveScreen').textContent = AppState.activeScreen;
  document.getElementById('stateWallet').textContent = `PKR ${AppState.walletBalance}`;
  
  const defaultVeh = AppState.vehicles.find(v => v.isDefault);
  document.getElementById('stateVehicle').textContent = defaultVeh ? defaultVeh.plate : 'None';
  
  document.getElementById('stateSlot').textContent = AppState.bookingSession.slot || 'None';
  
  // Also update wallet inside phone screen if loaded
  const walletTextEl = document.getElementById('walletBalanceText');
  if (walletTextEl) {
    walletTextEl.textContent = `PKR ${AppState.walletBalance}`;
  }
}

// --- Architecture Diagram Dynamic Flow ---
function updateArchitectureNodes(screenId) {
  const iotNode = document.getElementById('arch_iot');
  const cloudNode = document.getElementById('arch_cloud');
  const aiNode = document.getElementById('arch_ai');
  const connIotCloud = document.getElementById('conn_iot_cloud');
  const connCloudAi = document.getElementById('conn_cloud_ai');

  // Reset states
  [iotNode, cloudNode, aiNode].forEach(n => n.classList.remove('active'));
  [connIotCloud, connCloudAi].forEach(c => c.classList.remove('active'));

  if (screenId === 'home_map' || screenId === 'ai_recommendation') {
    iotNode.classList.add('active');
    connIotCloud.classList.add('active');
    cloudNode.classList.add('active');
    connCloudAi.classList.add('active');
    aiNode.classList.add('active');
  } else if (screenId === 'gate_entry' || screenId === 'route_to_slot') {
    iotNode.classList.add('active');
    connIotCloud.classList.add('active');
    cloudNode.classList.add('active');
  } else {
    cloudNode.classList.add('active');
  }
}

// --- Dynamic Island Notification System ---
function triggerDynamicIsland(text, duration = 4000) {
  const island = document.getElementById('dynamicIsland');
  const contentText = document.getElementById('islandText');
  
  contentText.textContent = text;
  island.classList.add('expanded');
  
  setTimeout(() => {
    dismissIslandNotification();
  }, duration);
}

function dismissIslandNotification() {
  const island = document.getElementById('dynamicIsland');
  island.classList.remove('expanded');
}

// ==========================================
// SCREEN LOGIC FLOW
// ==========================================

// --- Phone Login Submits ---
function handleLoginSubmit() {
  const phone = document.getElementById('loginPhone').value;
  if (!phone || phone.length < 9) {
    alert('Please enter a valid phone number');
    return;
  }
  navigateTo('otp');
}

function simulateGoogleLogin() {
  triggerDynamicIsland('Logged in with Google');
  navigateTo('location_permission');
}

function handleOtpSubmit() {
  const code = document.getElementById('otpCode').value;
  if (code !== '4821') {
    alert('Incorrect code. Use code 4821');
    return;
  }
  triggerDynamicIsland('OTP Verified Successfully');
  navigateTo('location_permission');
}

// --- Vehicle Type Select ---
function selectVehicleType(type, element) {
  AppState.bookingSession.vehicleType = type;
  
  const cards = element.parentNode.querySelectorAll('.zone-card');
  cards.forEach(c => c.classList.remove('selected'));
  element.classList.add('selected');
}

// --- Home Map & Parking Pins ---
function selectParkingPin(name) {
  triggerDynamicIsland(`Selected Pin: ${name}`);
  
  AppState.bookingSession.location = name + ' P1';
  if (name === 'Centaurus Mall') {
    AppState.bookingSession.address = 'Jinnah Avenue, F-8, Islamabad';
  } else if (name === 'Emporium Mall') {
    AppState.bookingSession.address = 'Abdul Haque Rd, Johar Town, Lahore';
  } else {
    AppState.bookingSession.address = 'Clifton Road, Block 4, Karachi';
  }
  
  navigateTo('parking_detail');
}

// --- Search Destination ---
function handleDestSearch(event) {
  if (event.key === 'Enter') {
    const val = document.getElementById('destSearchVal').value;
    selectRecentSearch(val);
  }
}

function selectCategory(cat) {
  triggerDynamicIsland(`Filtering category: ${cat}`);
  navigateTo('parking_listing');
}

function selectRecentSearch(term) {
  triggerDynamicIsland(`Searching for: ${term}`);
  AppState.bookingSession.location = term;
  navigateTo('parking_detail');
}

// --- Parking Listings ---
const LISTINGS_DATA = [
  { name: 'Centaurus Mall P1', address: 'Jinnah Avenue, Islamabad', rating: '4.8', spots: '24 spots', price: 'PKR 100/hr', ev: true },
  { name: 'Emporium Mall Parking', address: 'Johar Town, Lahore', rating: '4.5', spots: '15 spots', price: 'PKR 80/hr', ev: true },
  { name: 'Dolmen Mall Clifton', address: 'Clifton, Karachi', rating: '4.7', spots: '8 spots', price: 'PKR 120/hr', ev: false },
  { name: 'Mall One Parking', address: 'Gulberg III, Lahore', rating: '4.2', spots: '4 spots', price: 'PKR 150/hr', ev: false }
];

function renderParkingListings() {
  const container = document.getElementById('listingsContainer');
  container.innerHTML = '';
  
  LISTINGS_DATA.forEach(lst => {
    const card = document.createElement('div');
    card.className = 'zone-card';
    card.onclick = () => {
      AppState.bookingSession.location = lst.name;
      AppState.bookingSession.address = lst.address;
      navigateTo('parking_detail');
    };
    
    card.innerHTML = `
      <div class="zone-info">
        <span class="zone-name">${lst.name}</span>
        <span class="zone-desc">${lst.address}</span>
        <span class="text-xs text-primary font-bold" style="margin-top:0.25rem;">${lst.price} ${lst.ev ? '• ⚡ EV Available' : ''}</span>
      </div>
      <div class="zone-stat">
        <span class="zone-spots text-green">${lst.spots}</span>
        <div class="zone-pct">★ ${lst.rating}</div>
      </div>
    `;
    container.appendChild(card);
  });
}

// --- Booking Duration & Price Calculation ---
function calculatePrice() {
  const startSelect = document.getElementById('durationStartTime');
  const endSelect = document.getElementById('durationEndTime');
  
  const startVal = parseFloat(startSelect.value.split(':')[0]);
  const endVal = parseFloat(endSelect.value.split(':')[0]);
  
  let diff = endVal - startVal;
  if (diff <= 0) diff = 1.0; // minimum 1 hour
  
  const hourlyRate = 100;
  const totalPrice = diff * hourlyRate;
  
  AppState.bookingSession.duration = diff;
  AppState.bookingSession.price = totalPrice;
  AppState.bookingSession.startTime = startSelect.value;
  AppState.bookingSession.endTime = endSelect.value;

  document.getElementById('estimatedPriceText').textContent = `PKR ${totalPrice}`;
  document.getElementById('durationHoursText').textContent = `${diff.toFixed(1)} Hours (@ PKR ${hourlyRate}/hr)`;
}

// --- Zone Selection ---
function selectZone(zoneName, element) {
  AppState.bookingSession.zone = zoneName;
  
  const cards = element.parentNode.querySelectorAll('.zone-card');
  cards.forEach(c => c.classList.remove('selected'));
  element.classList.add('selected');
}

// --- Slot Selection Grid ---
const SLOTS_MAP = {
  'Civilian A': [
    { name: 'A-21', status: 'booked' },
    { name: 'A-22', status: 'booked' },
    { name: 'A-23', status: 'booked' },
    { name: 'A-24', status: 'available' },
    { name: 'A-25', status: 'available' },
    { name: 'A-26', status: 'booked' },
    { name: 'A-27', status: 'available' },
    { name: 'A-28', status: 'booked' }
  ],
  'EV Zone': [
    { name: 'EV-01', status: 'booked' },
    { name: 'EV-02', status: 'booked' },
    { name: 'EV-03', status: 'booked' },
    { name: 'EV-04', status: 'available' }
  ],
  'VIP Gated': [
    { name: 'VIP-1', status: 'booked' },
    { name: 'VIP-2', status: 'available' },
    { name: 'VIP-3', status: 'booked' },
    { name: 'VIP-4', status: 'available' }
  ]
};

function loadSlotGrid() {
  navigateTo('slot_selection');
  
  const zone = AppState.bookingSession.zone;
  document.getElementById('slotHeaderTitle').textContent = `Select Slot (${zone})`;
  document.getElementById('slotSelectedZoneName').textContent = `Zone: ${zone}`;
  
  const grid = document.getElementById('slotGrid');
  grid.innerHTML = '';
  
  AppState.bookingSession.slot = null;
  document.getElementById('selectedSlotText').textContent = 'None';
  document.getElementById('confirmSlotBtn').disabled = true;

  const slots = SLOTS_MAP[zone] || SLOTS_MAP['Civilian A'];
  
  slots.forEach(slot => {
    const box = document.createElement('div');
    box.className = `slot-box ${slot.status}`;
    
    box.innerHTML = `
      <span class="material-icons-round">${slot.status === 'booked' ? 'block' : 'directions_car'}</span>
      <span class="slot-name">${slot.name}</span>
      <span class="slot-status">${slot.status}</span>
    `;
    
    if (slot.status === 'available') {
      box.onclick = () => {
        const selectedBoxes = grid.querySelectorAll('.slot-box.selected');
        selectedBoxes.forEach(b => b.classList.remove('selected'));
        
        box.classList.add('selected');
        AppState.bookingSession.slot = slot.name;
        document.getElementById('selectedSlotText').textContent = slot.name;
        document.getElementById('confirmSlotBtn').disabled = false;
        
        triggerDynamicIsland(`Selected: ${slot.name}`);
        updateStateInspector();
      };
    }
    
    grid.appendChild(box);
  });
}

function confirmSlotBooking() {
  if (!AppState.bookingSession.slot) return;
  
  // Populate summary page
  document.getElementById('summaryZone').textContent = AppState.bookingSession.zone;
  document.getElementById('summarySlot').textContent = AppState.bookingSession.slot;
  document.getElementById('summaryTime').textContent = `Today, ${AppState.bookingSession.startTime} - ${AppState.bookingSession.endTime}`;
  
  const defaultVeh = AppState.vehicles.find(v => v.isDefault);
  document.getElementById('summaryVehicle').textContent = defaultVeh ? `${defaultVeh.name} (${defaultVeh.plate})` : 'Guest Vehicle';
  
  document.getElementById('summaryTotalBill').textContent = `PKR ${AppState.bookingSession.price}`;
  document.getElementById('paymentAmountText').textContent = `PKR ${AppState.bookingSession.price}`;
  
  navigateTo('booking_summary');
}

// --- Payment methods select ---
let selectedPaymentMethod = 'jazzcash';
function selectPaymentMethod(method, element) {
  selectedPaymentMethod = method;
  
  const cards = element.parentNode.querySelectorAll('.payment-method-card');
  cards.forEach(c => {
    c.classList.remove('selected');
    c.querySelector('.material-icons-round').textContent = 'radio_button_unchecked';
    c.querySelector('.material-icons-round').className = 'material-icons-round text-muted';
  });
  
  element.classList.add('selected');
  element.querySelector('.material-icons-round').textContent = 'radio_button_checked';
  element.querySelector('.material-icons-round').className = 'material-icons-round text-primary';
}

function processPayment() {
  if (AppState.walletBalance < AppState.bookingSession.price) {
    alert('Insufficient balance in wallet! Add funds first in simulator panel.');
    return;
  }
  
  triggerDynamicIsland('Processing Payment...', 2000);
  
  setTimeout(() => {
    // Deduct balance
    AppState.walletBalance -= AppState.bookingSession.price;
    updateStateInspector();
    
    // Add to bookings list
    const newBooking = {
      id: `#SP-${Math.floor(10000 + Math.random() * 90000)}`,
      location: AppState.bookingSession.location,
      slot: AppState.bookingSession.slot,
      date: 'Today, Oct 24',
      time: `${AppState.bookingSession.startTime} - ${AppState.bookingSession.endTime}`,
      price: AppState.bookingSession.price,
      status: 'upcoming'
    };
    AppState.bookings.unshift(newBooking);
    
    // Populate success details
    document.getElementById('successSlotText').textContent = AppState.bookingSession.slot;
    document.getElementById('successDurationText').textContent = `${AppState.bookingSession.startTime} - ${AppState.bookingSession.endTime}`;
    document.getElementById('successAmountText').textContent = `PKR ${AppState.bookingSession.price}`;
    
    // Populate QR pass details
    document.getElementById('qrPassSlot').textContent = AppState.bookingSession.slot;
    
    navigateTo('payment_success');
  }, 1500);
}

// --- Active Session Timer & Navigation ---
function startActiveSessionTimer() {
  if (AppState.timerInterval) clearInterval(AppState.timerInterval);
  
  AppState.timerSeconds = 7200; // Reset to 2 hours
  
  AppState.timerInterval = setInterval(() => {
    AppState.timerSeconds--;
    if (AppState.timerSeconds <= 0) {
      clearInterval(AppState.timerInterval);
      triggerDynamicIsland('Parking session expired!');
    }
    
    const hrs = Math.floor(AppState.timerSeconds / 3600);
    const mins = Math.floor((AppState.timerSeconds % 3600) / 60);
    const secs = AppState.timerSeconds % 60;
    
    const formatted = `${hrs < 10 ? '0' + hrs : hrs}:${mins < 10 ? '0' + mins : mins}:${secs < 10 ? '0' + secs : secs}`;
    
    const timerTextEl = document.getElementById('activeTimerText');
    if (timerTextEl) {
      timerTextEl.textContent = formatted;
    }
  }, 1000);
}

function startIndoorRouting() {
  navigateTo('route_to_slot');
  
  const progText = document.getElementById('routeProgressText');
  const progBar = document.getElementById('routeProgressBar');
  const instruction = document.getElementById('routeInstruction');
  const car = document.getElementById('carIndicator');
  
  // Reset navigation indicator animation states
  car.style.top = '280px';
  car.style.left = '160px';
  progBar.style.width = '10%';
  progText.textContent = 'Starting route...';
  instruction.textContent = 'Drive forward 20 meters following the blue path.';
  
  setTimeout(() => {
    car.style.top = '150px';
    progBar.style.width = '60%';
    progText.textContent = '50% Complete';
    instruction.textContent = 'Turn right in 5 meters.';
  }, 3000);

  setTimeout(() => {
    car.style.top = '150px';
    car.style.left = '250px';
    progBar.style.width = '100%';
    progText.textContent = 'Arrived';
    instruction.textContent = 'Welcome! Park inside Slot A-24.';
    triggerDynamicIsland('Arrived at slot A-24!');
    
    setTimeout(() => {
      navigateTo('active_timer');
    }, 2000);
  }, 6000);
}

// --- Bookings History filters ---
function filterBookings(status) {
  // Highlight subtab button
  const scrHistory = document.getElementById('scr_bookings_history');
  const btns = scrHistory.querySelectorAll('.btn-secondary');
  btns.forEach(b => b.classList.remove('active'));
  
  if (status === 'upcoming') btns[0].classList.add('active');
  if (status === 'completed') btns[1].classList.add('active');
  if (status === 'cancelled') btns[2].classList.add('active');
  
  renderBookingsHistory(status);
}

function renderBookingsHistory(status) {
  const container = document.getElementById('bookingsHistoryList');
  container.innerHTML = '';
  
  const filtered = AppState.bookings.filter(b => b.status === status);
  
  if (filtered.length === 0) {
    container.innerHTML = `<p class="text-xs text-muted text-center" style="margin:2rem 0;">No ${status} bookings found.</p>`;
    return;
  }
  
  filtered.forEach(b => {
    const card = document.createElement('div');
    card.className = 'zone-card';
    card.innerHTML = `
      <div class="zone-info">
        <span class="zone-name">${b.location}</span>
        <span class="zone-desc">Slot ${b.slot} • ${b.date}</span>
        <span class="text-xs text-muted" style="margin-top:0.25rem;">${b.time}</span>
      </div>
      <div class="zone-stat">
        <span class="zone-spots" style="font-size:0.75rem; color: ${status === 'upcoming' ? 'var(--primary)' : status === 'completed' ? '#10b981' : '#ef4444'}">${status.toUpperCase()}</span>
        <div class="zone-pct font-bold text-xs" style="margin-top:0.25rem;">PKR ${b.price}</div>
      </div>
    `;
    container.appendChild(card);
  });
}

// --- Manage Fleet ---
function renderVehiclesFleet() {
  const container = document.getElementById('vehicleListContainer');
  container.innerHTML = '';
  
  AppState.vehicles.forEach((veh, index) => {
    const card = document.createElement('div');
    card.className = `zone-card ${veh.isDefault ? 'selected' : ''}`;
    card.onclick = () => {
      AppState.vehicles.forEach(v => v.isDefault = false);
      veh.isDefault = true;
      triggerDynamicIsland(`Default vehicle: ${veh.name}`);
      renderVehiclesFleet();
      updateStateInspector();
    };
    
    card.innerHTML = `
      <div class="zone-info">
        <span class="zone-name flex-between" style="gap:0.5rem; width:100%;">
          ${veh.name}
          ${veh.isDefault ? '<span class="header-meta text-xs" style="background:var(--primary); color:#fff; border:none;">DEFAULT</span>' : ''}
        </span>
        <span class="zone-desc">${veh.plate}</span>
      </div>
    `;
    container.appendChild(card);
  });
}

function handleAddVehicleSubmit() {
  const name = document.getElementById('newVehName').value;
  const plate = document.getElementById('newVehPlate').value;
  
  if (!name || !plate) {
    alert('Please enter both name and plate number');
    return;
  }
  
  AppState.vehicles.push({ name, plate, isDefault: false });
  triggerDynamicIsland(`Added Vehicle: ${name}`);
  
  document.getElementById('newVehName').value = '';
  document.getElementById('newVehPlate').value = '';
  
  navigateTo('manage_vehicles');
}

// ==========================================
// SIMULATOR TRIGGERS (ADMIN CONTROL PANEL)
// ==========================================

function simulateGateTrigger() {
  // Can only trigger gate if user has paid for the session
  const paidBooking = AppState.bookings.find(b => b.status === 'upcoming');
  if (!paidBooking) {
    triggerDynamicIsland('No active booking! Please book a slot first.', 5000);
    return;
  }
  
  triggerDynamicIsland('Scanning QR Ticket...', 2000);
  
  setTimeout(() => {
    // Navigate to gate entry opened screen
    document.getElementById('gateEntrySlot').textContent = paidBooking.slot;
    navigateTo('gate_entry');
  }, 2000);
}

function simulateTimeExpiryAlert() {
  // Expand dynamic island with notification
  triggerDynamicIsland('Parking expires in 10 minutes! Tap to extend.', 6000);
}

function simulateAddFunds() {
  AppState.walletBalance += 500;
  triggerDynamicIsland('PKR 500 added to Wallet!');
  updateStateInspector();
}

function toggleVIPStatus() {
  AppState.isVip = !AppState.isVip;
  const badge = document.getElementById('profileVipBadge');
  if (badge) {
    if (AppState.isVip) {
      badge.textContent = '★ VIP Platinum Member';
      badge.style.background = 'linear-gradient(135deg, #1e293b 0%, #0f172a 100%)';
      badge.style.border = '1px solid var(--vip-gold)';
      badge.style.color = 'var(--vip-gold)';
      triggerDynamicIsland('VIP Membership Activated!');
    } else {
      badge.textContent = 'Premium Member';
      badge.style.background = 'linear-gradient(135deg, var(--vip-gold) 0%, #d97706 100%)';
      badge.style.border = 'none';
      badge.style.color = '#fff';
      triggerDynamicIsland('VIP Membership Disabled');
    }
  }
}
