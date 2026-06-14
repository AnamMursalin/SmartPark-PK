import React, { useContext, useEffect, useState } from 'react';
import {
  StyleSheet,
  Text,
  View,
  TouchableOpacity,
  ScrollView,
  TextInput,
  Dimensions,
  Platform,
  SafeAreaView,
  Animated,
  KeyboardAvoidingView
} from 'react-native';
import { MaterialIcons } from '@expo/vector-icons';
import { AppContext, Vehicle } from '@/state/AppContext';
import { Colors } from '@/theme/colors';

const { width: windowWidth, height: windowHeight } = Dimensions.get('window');

// --- Helper for layout width on web ---
const isWeb = Platform.OS === 'web';

export default function Index() {
  const context = useContext(AppContext);
  if (!context) {
    return <Text style={{ color: '#fff', textAlign: 'center', marginTop: 50 }}>Loading App State...</Text>;
  }

  const {
    activeScreen,
    setActiveScreen,
    walletBalance,
    setWalletBalance,
    isVip,
    setIsVip,
    vehicles,
    setVehicles,
    bookings,
    setBookings,
    bookingSession,
    setBookingSession,
    timerSeconds,
    setTimerSeconds
  } = context;

  // Local UI states
  const [phoneWidth, setPhoneWidth] = useState(windowWidth);
  const [phoneHeight, setPhoneHeight] = useState(windowHeight);
  const [islandText, setIslandText] = useState('Welcome back!');
  const [islandActive, setIslandActive] = useState(false);
  const [islandAnim] = useState(new Animated.Value(0));
  
  // Form states
  const [phoneInput, setPhoneInput] = useState('300 1234567');
  const [otpInput, setOtpInput] = useState('4821');
  const [searchQuery, setSearchQuery] = useState('');
  const [startTime, setStartTime] = useState('14:00');
  const [endTime, setEndTime] = useState('16:00');
  const [newVehName, setNewVehName] = useState('');
  const [newVehPlate, setNewVehPlate] = useState('');

  // Routing indicators animation state
  const [routeProgress, setRouteProgress] = useState('Starting route...');
  const [routeBarWidth, setRouteBarWidth] = useState(20);
  const [routeInstruction, setRouteInstruction] = useState('Drive forward 20m following the blue markers.');
  const [carTop, setCarTop] = useState(250);
  const [carLeft, setCarLeft] = useState(120);

  // Responsive layout check for Web
  useEffect(() => {
    if (isWeb) {
      const handleResize = () => {
        setPhoneWidth(Dimensions.get('window').width);
        setPhoneHeight(Dimensions.get('window').height);
      };
      const subscription = Dimensions.addEventListener('change', handleResize);
      return () => subscription.remove();
    }
  }, []);

  // Timer simulation hook
  useEffect(() => {
    let interval: any;
    if (activeScreen === 'active_timer') {
      interval = setInterval(() => {
        setTimerSeconds(prev => {
          if (prev <= 1) {
            clearInterval(interval);
            showIslandNotification('Parking timer has expired!');
            return 0;
          }
          return prev - 1;
        });
      }, 1000);
    }
    return () => clearInterval(interval);
  }, [activeScreen]);

  // Show auto transition splash
  useEffect(() => {
    if (activeScreen === 'splash') {
      const timer = setTimeout(() => {
        setActiveScreen('onboard1');
      }, 2000);
      return () => clearTimeout(timer);
    }
  }, [activeScreen]);

  // --- Dynamic Island Notification Banner ---
  const showIslandNotification = (text: string, duration = 4000) => {
    setIslandText(text);
    setIslandActive(true);
    Animated.spring(islandAnim, {
      toValue: 1,
      useNativeDriver: true,
      friction: 8,
      tension: 40
    }).start();

    setTimeout(() => {
      dismissNotification();
    }, duration);
  };

  const dismissNotification = () => {
    Animated.timing(islandAnim, {
      toValue: 0,
      duration: 250,
      useNativeDriver: true
    }).start(() => setIslandActive(false));
  };

  // --- Screen Navigation ---
  const navigateTo = (screen: string) => {
    setActiveScreen(screen);
    // Custom triggers on load
    if (screen === 'route_to_slot') {
      startIndoorRoutingAnimation();
    }
  };

  // --- IoT Simulator Operations ---
  const simulateGateScanner = () => {
    const activeBooking = bookings.find(b => b.status === 'upcoming');
    if (!activeBooking) {
      showIslandNotification('No active reservation found!');
      return;
    }
    showIslandNotification('Scanning QR Entry Ticket...', 2000);
    setTimeout(() => {
      navigateTo('gate_entry');
    }, 2000);
  };

  const simulate10MinExpiry = () => {
    showIslandNotification('Parking expires in 10 minutes! Tap to extend.', 6000);
  };

  const simulateAddFunds = () => {
    setWalletBalance(prev => prev + 500);
    showIslandNotification('PKR 500 added to Wallet!');
  };

  const toggleVIPStatus = () => {
    setIsVip(!isVip);
    showIslandNotification(isVip ? 'VIP Membership Deactivated' : 'VIP Platinum Membership Active!');
  };

  // --- Booking Operations ---
  const handlePayment = () => {
    if (walletBalance < bookingSession.price) {
      alert('Insufficient wallet balance. Please add funds first!');
      return;
    }

    showIslandNotification('Processing Payment...', 2000);
    setTimeout(() => {
      setWalletBalance(prev => prev - bookingSession.price);
      
      const newBookingObj = {
        id: `#SP-${Math.floor(10000 + Math.random() * 90000)}`,
        location: bookingSession.location,
        slot: bookingSession.slot || 'A-24',
        date: 'Today, Oct 24',
        time: `${bookingSession.startTime} - ${bookingSession.endTime}`,
        price: bookingSession.price,
        status: 'upcoming' as const
      };
      setBookings(prev => [newBookingObj, ...prev]);
      setTimerSeconds(7200); // reset 2 hours
      navigateTo('payment_success');
    }, 1500);
  };

  // --- Duration price check ---
  const updateDurationTime = (start: string, end: string) => {
    setStartTime(start);
    setEndTime(end);

    const startVal = parseFloat(start.split(':')[0]);
    const endVal = parseFloat(end.split(':')[0]);
    let diff = endVal - startVal;
    if (diff <= 0) diff = 1.0;

    const hourlyRate = 100;
    const finalPrice = diff * hourlyRate;

    setBookingSession(prev => ({
      ...prev,
      startTime: start,
      endTime: end,
      duration: diff,
      price: finalPrice
    }));
  };

  // --- Indoor Navigation Simulation ---
  const startIndoorRoutingAnimation = () => {
    setCarTop(250);
    setCarLeft(120);
    setRouteBarWidth(15);
    setRouteProgress('Starting route...');
    setRouteInstruction('Drive forward 20 meters following the blue path.');

    setTimeout(() => {
      setCarTop(150);
      setRouteBarWidth(60);
      setRouteProgress('50% Complete');
      setRouteInstruction('Turn right in 5 meters.');
    }, 3000);

    setTimeout(() => {
      setCarLeft(210);
      setRouteBarWidth(100);
      setRouteProgress('Arrived');
      setRouteInstruction('Welcome! Park inside Slot A-24.');
      showIslandNotification('Arrived at Slot A-24!');
      
      setTimeout(() => {
        navigateTo('active_timer');
      }, 2000);
    }, 6000);
  };

  // --- Format Timer ---
  const formatTimer = (totalSeconds: number) => {
    const hrs = Math.floor(totalSeconds / 3600);
    const mins = Math.floor((totalSeconds % 3600) / 60);
    const secs = totalSeconds % 60;
    return `${hrs < 10 ? '0' + hrs : hrs}:${mins < 10 ? '0' + mins : mins}:${secs < 10 ? '0' + secs : secs}`;
  };

  // ==========================================
  // SCREEN RENDERING FUNCTIONS
  // ==========================================

  // 1. Splash
  const renderSplash = () => (
    <View style={styles.splashContainer}>
      <View style={styles.splashLogo}>
        <MaterialIcons name="local-parking" size={56} color="#fff" />
      </View>
      <Text style={styles.splashTitle}>SmartPark PK</Text>
      <Text style={styles.splashSubtitle}>Smart Parking, Made Simple</Text>
      <Text style={styles.splashVersion}>Precision Urbanist UI • v2.4.0</Text>
    </View>
  );

  // 2-4. Onboarding
  const renderOnboarding = (step: number) => {
    const stepConfigs = [
      { title: 'Find Nearby Parking', desc: 'Find parking easily in malls, hospitals, offices, universities, and busy city areas across Pakistan.', icon: 'map' },
      { title: 'Reserve Your Slot', desc: 'No more circling around. Book your preferred parking slot for minutes, hours, or a full day in advance.', icon: 'event-seat' },
      { title: 'Instant Payment', desc: 'Pay seamlessly using JazzCash, Easypaisa, Raast, or State Bank QR directly inside the app.', icon: 'payments' }
    ];
    const config = stepConfigs[step - 1];

    return (
      <View style={styles.onboardContainer}>
        <TouchableOpacity style={styles.skipBtn} onPress={() => navigateTo('login')}>
          <Text style={styles.skipText}>Skip</Text>
        </TouchableOpacity>
        
        <View style={styles.onboardImgContainer}>
          <View style={styles.onboardCircle} />
          <MaterialIcons name={config.icon as any} size={84} color={Colors.primary} style={styles.onboardIcon} />
        </View>

        <View style={styles.onboardContent}>
          <Text style={styles.onboardTitle}>{config.title}</Text>
          <Text style={styles.onboardDesc}>{config.desc}</Text>
        </View>

        <View style={styles.onboardFooter}>
          <View style={styles.onboardDots}>
            {[1, 2, 3].map(i => (
              <View key={i} style={[styles.onboardDot, i === step && styles.onboardDotActive]} />
            ))}
          </View>
          <TouchableOpacity 
            style={styles.onboardNextBtn} 
            onPress={() => navigateTo(step === 3 ? 'login' : `onboard${step + 1}`)}
          >
            <MaterialIcons name={step === 3 ? 'done' : 'arrow-forward'} size={24} color="#fff" />
          </TouchableOpacity>
        </View>
      </View>
    );
  };

  // 5. Login
  const renderLogin = () => (
    <KeyboardAvoidingView behavior="padding" style={styles.screenScroll}>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <View style={styles.loginHero}>
          <MaterialIcons name="local-parking" size={48} color={Colors.primary} />
          <Text style={styles.loginTitle}>Welcome to SmartPark</Text>
          <Text style={styles.loginSubtitle}>Enter your phone number to continue</Text>
        </View>

        <View style={styles.inputGroup}>
          <Text style={styles.inputLabel}>Phone Number</Text>
          <View style={styles.inputWrapper}>
            <Text style={styles.phonePrefix}>+92</Text>
            <TextInput
              style={styles.textInput}
              keyboardType="phone-pad"
              value={phoneInput}
              onChangeText={setPhoneInput}
              placeholder="300 1234567"
              placeholderTextColor={Colors.textMuted}
            />
          </View>
        </View>

        <TouchableOpacity style={styles.btnPrimary} onPress={() => navigateTo('otp')}>
          <Text style={styles.btnPrimaryText}>Continue</Text>
        </TouchableOpacity>

        <Text style={styles.orText}>OR</Text>

        <TouchableOpacity style={styles.btnSecondary} onPress={() => navigateTo('location_permission')}>
          <Text style={styles.btnSecondaryText}>Continue with Google</Text>
        </TouchableOpacity>
        
        <TouchableOpacity style={[styles.btnSecondary, { marginTop: 10 }]} onPress={() => navigateTo('location_permission')}>
          <Text style={styles.btnSecondaryText}>Continue as Guest</Text>
        </TouchableOpacity>

        <Text style={styles.termsText}>
          By continuing, you agree to our Terms of Service and Privacy Policy
        </Text>
      </ScrollView>
    </KeyboardAvoidingView>
  );

  // 6. OTP Screen
  const renderOTP = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('login')}>
          <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>OTP Verification</Text>
        <View style={{ width: 24 }} />
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <View style={styles.loginHero}>
          <MaterialIcons name="lock" size={48} color={Colors.primary} />
          <Text style={styles.loginSubtitle}>We've sent a 4-digit code to +92 {phoneInput}</Text>
        </View>

        <View style={styles.inputGroup}>
          <Text style={styles.inputLabel}>Verification Code</Text>
          <View style={styles.inputWrapper}>
            <TextInput
              style={[styles.textInput, { textAlign: 'center', fontSize: 22, letterSpacing: 8 }]}
              keyboardType="number-pad"
              maxLength={4}
              value={otpInput}
              onChangeText={setOtpInput}
            />
          </View>
        </View>

        <TouchableOpacity style={styles.btnPrimary} onPress={() => navigateTo('location_permission')}>
          <Text style={styles.btnPrimaryText}>Verify & Continue</Text>
        </TouchableOpacity>
      </ScrollView>
    </View>
  );

  // 7. Location Permission
  const renderLocationPermission = () => (
    <View style={styles.permissionContainer}>
      <MaterialIcons name="my-location" size={84} color={Colors.primary} style={styles.pulseIcon} />
      <Text style={styles.onboardTitle}>Enable Precise Location</Text>
      <Text style={styles.onboardDesc}>SmartPark needs your precise location to show nearby available slots and enable seamless navigation.</Text>
      
      <TouchableOpacity style={styles.btnPrimary} onPress={() => navigateTo('vehicle_type')}>
        <Text style={styles.btnPrimaryText}>Allow Location Access</Text>
      </TouchableOpacity>
      <TouchableOpacity style={[styles.btnSecondary, { marginTop: 12 }]} onPress={() => navigateTo('vehicle_type')}>
        <Text style={styles.btnSecondaryText}>No, Select Location Manually</Text>
      </TouchableOpacity>
    </View>
  );

  // 8. Vehicle Type Selection
  const renderVehicleType = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('location_permission')}>
          <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>Select Vehicle</Text>
        <View style={{ width: 24 }} />
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <Text style={styles.screenDesc}>Choose the vehicle you're driving to find the best-suited parking spot in the city.</Text>
        
        {['car', 'bike', 'ev', 'vip'].map(vType => {
          const isSelected = bookingSession.vehicleType === vType;
          return (
            <TouchableOpacity 
              key={vType}
              style={[styles.zoneCard, isSelected && styles.zoneCardSelected]}
              onPress={() => setBookingSession(prev => ({ ...prev, vehicleType: vType }))}
            >
              <View style={styles.flexRow}>
                <MaterialIcons 
                  name={vType === 'car' ? 'directions-car' : vType === 'bike' ? 'two-wheeler' : vType === 'ev' ? 'electric-car' : 'stars'} 
                  size={24} 
                  color={vType === 'ev' ? Colors.accentGreen : vType === 'vip' ? Colors.vipGold : Colors.primary} 
                  style={{ marginRight: 12 }}
                />
                <View style={styles.flex1}>
                  <Text style={styles.zoneName}>{vType.toUpperCase()}</Text>
                  <Text style={styles.zoneDesc}>
                    {vType === 'car' && 'Standard size civilian slots'}
                    {vType === 'bike' && 'Two-wheeler parking spaces'}
                    {vType === 'ev' && 'Equipped with 22kW/50kW charging ports'}
                    {vType === 'vip' && 'Prime proximity slots with RFID gates'}
                  </Text>
                </View>
              </View>
            </TouchableOpacity>
          );
        })}

        <TouchableOpacity style={[styles.btnPrimary, { marginTop: 16 }]} onPress={() => navigateTo('home_map')}>
          <Text style={styles.btnPrimaryText}>Confirm Vehicle Selection</Text>
        </TouchableOpacity>
      </ScrollView>
    </View>
  );

  // 9. Home Map (Simulated Overlay)
  const renderHomeMap = () => (
    <View style={styles.flex1}>
      {/* Map Background Simulation */}
      <View style={styles.mapBg}>
        <View style={styles.mapGridLine} />
        {/* Map Pins */}
        <TouchableOpacity style={[styles.mapPin, { top: 120, left: 40 }]} onPress={() => {
          setBookingSession(prev => ({ ...prev, location: 'Emporium Mall P1', address: 'Johar Town, Lahore' }));
          navigateTo('parking_detail');
        }}>
          <View style={styles.pinLabel}><Text style={styles.pinText}>Emporium (15 spots)</Text></View>
          <View style={styles.pinPoint} />
        </TouchableOpacity>
        
        <TouchableOpacity style={[styles.mapPin, { top: 220, left: 180 }]} onPress={() => {
          setBookingSession(prev => ({ ...prev, location: 'Centaurus Mall P1', address: 'Jinnah Avenue, F-8, Islamabad' }));
          navigateTo('parking_detail');
        }}>
          <View style={[styles.pinLabel, styles.pinLabelAi]}><Text style={[styles.pinText, { color: '#000' }]}>★ AI Centaurus (24 spots)</Text></View>
          <View style={[styles.pinPoint, { backgroundColor: Colors.accentGreenNeon }]} />
        </TouchableOpacity>

        <TouchableOpacity style={[styles.mapPin, { top: 380, left: 80 }]} onPress={() => {
          setBookingSession(prev => ({ ...prev, location: 'Dolmen Mall Clifton', address: 'Clifton, Karachi' }));
          navigateTo('parking_detail');
        }}>
          <View style={styles.pinLabel}><Text style={styles.pinText}>Dolmen Mall (8 spots)</Text></View>
          <View style={styles.pinPoint} />
        </TouchableOpacity>
      </View>

      {/* Floating Top Search Bar */}
      <View style={styles.floatingSearch}>
        <View style={[styles.inputWrapper, { backgroundColor: 'rgba(7, 18, 32, 0.95)', borderRadius: 99 }]}>
          <MaterialIcons name="search" size={20} color={Colors.textMuted} style={{ marginRight: 8 }} />
          <TextInput
            style={styles.textInput}
            placeholder="Search destination..."
            placeholderTextColor={Colors.textMuted}
            onFocus={() => navigateTo('search_dest')}
          />
        </View>
      </View>

      {/* Floating Bottom Card */}
      <View style={styles.mapFloatingCardContainer}>
        <View style={styles.mapOverlayCard}>
          <View style={styles.flexRowBetween}>
            <View>
              <Text style={styles.cardHeaderTitle}>Centaurus Mall P1</Text>
              <Text style={styles.cardSubtitle}>Jinnah Avenue, F-8, Islamabad</Text>
            </View>
            <Text style={{ color: Colors.vipGold, fontWeight: 'bold' }}>★ 4.8</Text>
          </View>
          <View style={styles.occupancyBadge}>
            <Text style={styles.occupancyText}>Occupancy Status: 24 spots free</Text>
          </View>
          <TouchableOpacity style={styles.btnPrimary} onPress={() => navigateTo('parking_detail')}>
            <Text style={styles.btnPrimaryText}>Book Slot Now</Text>
          </TouchableOpacity>
        </View>
      </View>
    </View>
  );

  // 10. Search Destination
  const renderSearchDest = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('home_map')}>
          <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>Search Destination</Text>
        <View style={{ width: 24 }} />
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <View style={styles.inputWrapper}>
          <MaterialIcons name="search" size={20} color={Colors.textMuted} style={{ marginRight: 8 }} />
          <TextInput
            style={styles.textInput}
            value={searchQuery}
            onChangeText={setSearchQuery}
            placeholder="Where would you like to park?"
            placeholderTextColor={Colors.textMuted}
            onSubmitEditing={() => navigateTo('parking_listing')}
          />
        </View>

        <Text style={styles.simGroupTitle}>Popular Categories</Text>
        <View style={styles.categoriesContainer}>
          {['👜 Malls', '🏥 Hospitals', '🍔 Foods', '💼 Offices'].map(cat => (
            <TouchableOpacity key={cat} style={styles.metaBadge} onPress={() => navigateTo('parking_listing')}>
              <Text style={styles.metaBadgeText}>{cat}</Text>
            </TouchableOpacity>
          ))}
        </View>

        <Text style={styles.simGroupTitle}>Recent Searches</Text>
        <TouchableOpacity style={styles.recentItem} onPress={() => {
          setBookingSession(prev => ({ ...prev, location: 'Centaurus Mall P1', address: 'Jinnah Avenue, F-8, Islamabad' }));
          navigateTo('parking_detail');
        }}>
          <View style={styles.flexRowBetween}>
            <View style={styles.flexRow}>
              <MaterialIcons name="history" size={20} color={Colors.textMuted} style={{ marginRight: 8 }} />
              <Text style={styles.textMain}>Centaurus Mall P1, Islamabad</Text>
            </View>
            <MaterialIcons name="north-west" size={16} color={Colors.textMuted} />
          </View>
        </TouchableOpacity>

        <TouchableOpacity style={styles.recentItem} onPress={() => {
          setBookingSession(prev => ({ ...prev, location: 'Emporium Mall Parking', address: 'Johar Town, Lahore' }));
          navigateTo('parking_detail');
        }}>
          <View style={styles.flexRowBetween}>
            <View style={styles.flexRow}>
              <MaterialIcons name="history" size={20} color={Colors.textMuted} style={{ marginRight: 8 }} />
              <Text style={styles.textMain}>Emporium Mall Parking, Lahore</Text>
            </View>
            <MaterialIcons name="north-west" size={16} color={Colors.textMuted} />
          </View>
        </TouchableOpacity>
      </ScrollView>
    </View>
  );

  // 11. Parking Listing
  const renderParkingListing = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('home_map')}>
          <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>Parking Listings</Text>
        <TouchableOpacity onPress={() => {}}>
          <MaterialIcons name="filter-list" size={24} color={Colors.textSub} />
        </TouchableOpacity>
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginBottom: 12 }}>
          <View style={[styles.metaBadge, styles.metaBadgeActive]}><Text style={styles.metaBadgeTextActive}>Nearest</Text></View>
          <View style={styles.metaBadge}><Text style={styles.metaBadgeText}>Cheapest</Text></View>
          <View style={styles.metaBadge}><Text style={styles.metaBadgeText}>★ 4.5+</Text></View>
          <View style={styles.metaBadge}><Text style={styles.metaBadgeText}>⚡ EV Ready</Text></View>
        </ScrollView>

        {[
          { name: 'Centaurus Mall P1', address: 'Jinnah Avenue, Islamabad', rating: '4.8', spots: '24 spots', price: 'PKR 100/hr', ev: true },
          { name: 'Emporium Mall Parking', address: 'Johar Town, Lahore', rating: '4.5', spots: '15 spots', price: 'PKR 80/hr', ev: true },
          { name: 'Dolmen Mall Clifton', address: 'Clifton, Karachi', rating: '4.7', spots: '8 spots', price: 'PKR 120/hr', ev: false }
        ].map((lst, idx) => (
          <TouchableOpacity 
            key={idx} 
            style={styles.zoneCard}
            onPress={() => {
              setBookingSession(prev => ({ ...prev, location: lst.name, address: lst.address }));
              navigateTo('parking_detail');
            }}
          >
            <View style={styles.flexRowBetween}>
              <View style={styles.flex1}>
                <Text style={styles.zoneName}>{lst.name}</Text>
                <Text style={styles.zoneDesc}>{lst.address}</Text>
                <Text style={{ fontSize: 11, color: Colors.primary, fontWeight: 'bold', marginTop: 4 }}>
                  {lst.price} {lst.ev ? '• ⚡ EV Available' : ''}
                </Text>
              </View>
              <View style={{ alignItems: 'flex-end' }}>
                <Text style={{ color: Colors.accentGreen, fontWeight: 'bold' }}>{lst.spots}</Text>
                <Text style={{ color: Colors.vipGold, fontSize: 12, marginTop: 4 }}>★ {lst.rating}</Text>
              </View>
            </View>
          </TouchableOpacity>
        ))}
      </ScrollView>
    </View>
  );

  // 12. Parking Detail
  const renderParkingDetail = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('home_map')}>
          <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>Parking Details</Text>
        <TouchableOpacity onPress={() => {}}>
          <MaterialIcons name="navigation" size={24} color={Colors.textSub} />
        </TouchableOpacity>
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <View style={styles.detailMapPreview}>
          <Text style={{ color: Colors.textMuted, fontSize: 12 }}>Map Preview Context</Text>
          <Text style={styles.textMain}>{bookingSession.location}</Text>
        </View>

        <View style={{ marginVertical: 12 }}>
          <View style={styles.flexRowBetween}>
            <Text style={{ fontSize: 20, fontWeight: 'bold', color: '#fff' }}>{bookingSession.location}</Text>
            <Text style={{ color: Colors.vipGold, fontWeight: 'bold' }}>★ 4.8</Text>
          </View>
          <Text style={[styles.cardSubtitle, { marginTop: 4 }]}>{bookingSession.address}</Text>
        </View>

        <View style={styles.flexRowBetween}>
          <View style={[styles.statCardMobile, { flex: 1, marginRight: 8 }]}>
            <Text style={styles.statLabel}>Opening Hours</Text>
            <Text style={styles.statVal}>Open 24/7</Text>
          </View>
          <View style={[styles.statCardMobile, { flex: 1 }]}>
            <Text style={styles.statLabel}>Available Spots</Text>
            <Text style={[styles.statVal, { color: Colors.accentGreen }]}>24 spots free</Text>
          </View>
        </View>

        <Text style={styles.simGroupTitle}>Features</Text>
        <View style={styles.categoriesContainer}>
          <View style={styles.metaBadge}><Text style={styles.metaBadgeText}>⚡ EV Charger</Text></View>
          <View style={styles.metaBadge}><Text style={styles.metaBadgeText}>♿ Disabled Slots</Text></View>
          <View style={styles.metaBadge}><Text style={styles.metaBadgeText}>🛡️ 24/7 Guard</Text></View>
        </View>

        <View style={[styles.flexRow, { marginTop: 24 }]}>
          <TouchableOpacity style={[styles.btnSecondary, { flex: 1, marginRight: 8 }]} onPress={() => alert('Dialing... 051-111-232')}>
            <MaterialIcons name="phone" size={20} color="#fff" />
          </TouchableOpacity>
          <TouchableOpacity style={[styles.btnPrimary, { flex: 3 }]} onPress={() => navigateTo('booking_duration')}>
            <Text style={styles.btnPrimaryText}>Book Slot Now</Text>
          </TouchableOpacity>
        </View>
      </ScrollView>
    </View>
  );

  // 13. Booking Duration Picker
  const renderBookingDuration = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('parking_detail')}>
          <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>Booking Duration</Text>
        <View style={{ width: 24 }} />
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <View style={[styles.appCardMobile, { borderLeftColor: Colors.primary, borderLeftWidth: 4 }]}>
          <Text style={styles.statLabel}>SELECTED LOCATION</Text>
          <Text style={styles.cardHeaderTitle}>{bookingSession.location}</Text>
        </View>

        <View style={styles.inputGroup}>
          <Text style={styles.inputLabel}>Date Selection</Text>
          <View style={styles.inputWrapper}>
            <MaterialIcons name="calendar-today" size={20} color={Colors.textMuted} style={{ marginRight: 8 }} />
            <Text style={styles.textMain}>Today (Oct 24, 2023)</Text>
          </View>
        </View>

        <View style={styles.flexRowBetween}>
          <View style={{ flex: 1, marginRight: 8 }}>
            <Text style={styles.inputLabel}>Start Time</Text>
            <View style={styles.inputWrapper}>
              <TextInput
                style={styles.textInput}
                value={startTime}
                onChangeText={val => updateDurationTime(val, endTime)}
                placeholder="14:00"
              />
            </View>
          </View>
          <View style={{ flex: 1 }}>
            <Text style={styles.inputLabel}>End Time</Text>
            <View style={styles.inputWrapper}>
              <TextInput
                style={styles.textInput}
                value={endTime}
                onChangeText={val => updateDurationTime(startTime, val)}
                placeholder="16:00"
              />
            </View>
          </View>
        </View>

        <View style={[styles.appCardMobile, styles.flexRowBetween, { marginVertical: 16 }]}>
          <View>
            <Text style={styles.statLabel}>ESTIMATED PRICE</Text>
            <Text style={{ fontSize: 20, fontWeight: 'bold', color: Colors.primary }}>PKR {bookingSession.price}</Text>
          </View>
          <Text style={{ fontSize: 11, color: Colors.textMuted }}>
            {bookingSession.duration.toFixed(1)} Hours (@ PKR 100/hr)
          </Text>
        </View>

        <TouchableOpacity style={styles.btnPrimary} onPress={() => navigateTo('zone_selection')}>
          <Text style={styles.btnPrimaryText}>Select Zone</Text>
        </TouchableOpacity>
      </ScrollView>
    </View>
  );

  // 14. Zone Selection
  const renderZoneSelection = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('booking_duration')}>
          <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>Select Zone</Text>
        <View style={{ width: 24 }} />
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <Text style={styles.screenDesc}>Choose your preferred parking area in {bookingSession.location}</Text>
        
        {[
          { name: 'Civilian A', desc: 'Standard slots (Level B1)', spots: '24 Spots', pct: '45% Full' },
          { name: 'EV Zone', desc: 'With Type-2 Charging Points (Level B1)', spots: '8 Spots', pct: 'Available', isEv: true },
          { name: 'VIP Gated', desc: 'RFID access, close to elevators (Level B1)', spots: '12 Spots', pct: 'RFID Only', isVip: true }
        ].map(zone => {
          const isSelected = bookingSession.zone === zone.name;
          return (
            <TouchableOpacity 
              key={zone.name}
              style={[styles.zoneCard, isSelected && styles.zoneCardSelected]}
              onPress={() => setBookingSession(prev => ({ ...prev, zone: zone.name }))}
            >
              <View style={styles.flexRowBetween}>
                <View>
                  <Text style={styles.zoneName}>{zone.isEv ? '⚡ ' : zone.isVip ? '⭐ ' : ''}{zone.name}</Text>
                  <Text style={styles.zoneDesc}>{zone.desc}</Text>
                </View>
                <View style={{ alignItems: 'flex-end' }}>
                  <Text style={{ fontWeight: 'bold', color: Colors.textMain }}>{zone.spots}</Text>
                  <Text style={{ fontSize: 11, color: Colors.textMuted, marginTop: 2 }}>{zone.pct}</Text>
                </View>
              </View>
            </TouchableOpacity>
          );
        })}

        <TouchableOpacity style={[styles.btnPrimary, { marginTop: 16 }]} onPress={() => navigateTo('slot_selection')}>
          <Text style={styles.btnPrimaryText}>Next: Select Slot</Text>
        </TouchableOpacity>
      </ScrollView>
    </View>
  );

  // 15. Slot Selection
  const renderSlotSelection = () => {
    const slots = [
      { name: 'A-21', status: 'booked' },
      { name: 'A-22', status: 'booked' },
      { name: 'A-23', status: 'booked' },
      { name: 'A-24', status: 'available' },
      { name: 'A-25', status: 'available' },
      { name: 'A-26', status: 'booked' },
      { name: 'A-27', status: 'available' },
      { name: 'A-28', status: 'booked' }
    ];

    return (
      <View style={styles.flex1}>
        <View style={styles.appHeader}>
          <TouchableOpacity onPress={() => navigateTo('zone_selection')}>
            <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
          </TouchableOpacity>
          <Text style={styles.appHeaderTitle}>Select Slot</Text>
          <View style={{ width: 24 }} />
        </View>
        <ScrollView contentContainerStyle={styles.scrollPadding}>
          <View style={styles.flexRowBetween}>
            <Text style={{ fontSize: 12, color: Colors.textMuted }}>Zone: {bookingSession.zone}</Text>
            <View style={styles.flexRow}>
              <View style={[styles.onboardDot, { backgroundColor: Colors.primary, width: 10, height: 10, marginRight: 6 }]} />
              <Text style={{ fontSize: 12, color: Colors.textMuted }}>Selected</Text>
            </View>
          </View>

          {/* Slot Grid Mockup */}
          <View style={styles.slotGrid}>
            {slots.map(slot => {
              const isSelected = bookingSession.slot === slot.name;
              const isBooked = slot.status === 'booked';
              return (
                <TouchableOpacity 
                  key={slot.name}
                  disabled={isBooked}
                  style={[
                    styles.slotBox, 
                    isBooked && styles.slotBoxBooked,
                    isSelected && styles.slotBoxSelected
                  ]}
                  onPress={() => {
                    setBookingSession(prev => ({ ...prev, slot: slot.name }));
                    showIslandNotification(`Selected: ${slot.name}`);
                  }}
                >
                  <MaterialIcons name={isBooked ? 'block' : 'directions-car'} size={20} color={isSelected ? '#fff' : isBooked ? Colors.textMuted : Colors.primary} />
                  <Text style={[styles.slotText, isSelected && { color: '#fff' }]}>{slot.name}</Text>
                  <Text style={[styles.slotStatusText, isSelected && { color: '#fff' }]}>{slot.status}</Text>
                </TouchableOpacity>
              );
            })}
          </View>

          <View style={[styles.appCardMobile, styles.flexRowBetween, { marginVertical: 16 }]}>
            <View>
              <Text style={styles.statLabel}>Selected Slot</Text>
              <Text style={styles.cardHeaderTitle}>{bookingSession.slot || 'None'}</Text>
            </View>
            <TouchableOpacity 
              disabled={!bookingSession.slot}
              style={[styles.btnPrimary, { width: 'auto', paddingHorizontal: 16 }, !bookingSession.slot && { opacity: 0.5 }]} 
              onPress={() => navigateTo('booking_summary')}
            >
              <Text style={styles.btnPrimaryText}>Confirm</Text>
            </TouchableOpacity>
          </View>
        </ScrollView>
      </View>
    );
  };

  // 16. Booking Summary
  const renderBookingSummary = () => {
    const defaultVeh = vehicles.find(v => v.isDefault) || vehicles[0];

    return (
      <View style={styles.flex1}>
        <View style={styles.appHeader}>
          <TouchableOpacity onPress={() => navigateTo('slot_selection')}>
            <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
          </TouchableOpacity>
          <Text style={styles.appHeaderTitle}>Booking Summary</Text>
          <View style={{ width: 24 }} />
        </View>
        <ScrollView contentContainerStyle={styles.scrollPadding}>
          <View style={styles.appCardMobile}>
            <Text style={styles.statLabel}>Active Selection</Text>
            <Text style={[styles.cardHeaderTitle, { fontSize: 16 }]}>{bookingSession.location}</Text>
            
            <View style={[styles.flexRowBetween, { flexWrap: 'wrap', marginTop: 12 }]}>
              <View style={{ width: '50%', marginBottom: 10 }}>
                <Text style={styles.statLabel}>Zone</Text>
                <Text style={styles.textMain}>{bookingSession.zone}</Text>
              </View>
              <View style={{ width: '50%', marginBottom: 10 }}>
                <Text style={styles.statLabel}>Slot</Text>
                <Text style={[styles.textMain, { color: Colors.primary }]}>{bookingSession.slot}</Text>
              </View>
              <View style={{ width: '50%' }}>
                <Text style={styles.statLabel}>Duration</Text>
                <Text style={styles.textMain}>{bookingSession.startTime} - {bookingSession.endTime}</Text>
              </View>
              <View style={{ width: '50%' }}>
                <Text style={styles.statLabel}>Vehicle</Text>
                <Text style={styles.textMain}>{defaultVeh ? defaultVeh.plate : 'LEA-1234'}</Text>
              </View>
            </View>
          </View>

          <View style={[styles.appCardMobile, styles.flexRowBetween, { marginVertical: 16 }]}>
            <Text style={styles.zoneName}>Total Bill</Text>
            <Text style={{ fontSize: 20, fontWeight: 'bold', color: Colors.primary }}>PKR {bookingSession.price}</Text>
          </View>

          <TouchableOpacity style={styles.btnPrimary} onPress={() => navigateTo('payment_method')}>
            <Text style={styles.btnPrimaryText}>Proceed to Payment</Text>
          </TouchableOpacity>
        </ScrollView>
      </View>
    );
  };

  // 17. Payment Methods Selection
  const renderPaymentMethod = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('booking_summary')}>
          <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>Payment Method</Text>
        <View style={{ width: 24 }} />
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <View style={{ alignItems: 'center', marginBottom: 16 }}>
          <Text style={styles.statLabel}>TOTAL AMOUNT TO PAY</Text>
          <Text style={{ fontSize: 26, fontWeight: 'bold', color: Colors.primary }}>PKR {bookingSession.price}</Text>
          <Text style={{ fontSize: 11, color: Colors.textMuted, marginTop: 4 }}>Valid for 15:00 mins</Text>
        </View>

        <Text style={styles.simGroupTitle}>Select Method</Text>
        
        {['jazzcash', 'easypaisa', 'raast'].map(pm => (
          <TouchableOpacity 
            key={pm}
            style={styles.paymentMethodCard}
            onPress={handlePayment}
          >
            <View style={styles.flexRow}>
              <Text style={[
                styles.payLogo,
                pm === 'jazzcash' && { color: '#f59e0b' },
                pm === 'easypaisa' && { color: '#10b981' },
                pm === 'raast' && { color: '#3b82f6' }
              ]}>
                {pm === 'jazzcash' ? 'JazzCash' : pm === 'easypaisa' ? 'Easypaisa' : 'Raast'}
              </Text>
              <View style={{ marginLeft: 12 }}>
                <Text style={styles.textMain}>{pm === 'jazzcash' ? 'JazzCash Wallet' : pm === 'easypaisa' ? 'Easypaisa Wallet' : 'Raast Instant Pay'}</Text>
                <Text style={styles.cardSubtitle}>Deduct directly from mobile account</Text>
              </View>
            </View>
          </TouchableOpacity>
        ))}
      </ScrollView>
    </View>
  );

  // 18. Payment Success
  const renderPaymentSuccess = () => (
    <View style={styles.permissionContainer}>
      <MaterialIcons name="check-circle" size={84} color={Colors.accentGreen} style={{ marginBottom: 12 }} />
      <Text style={styles.onboardTitle}>Payment Successful!</Text>
      <Text style={styles.onboardDesc}>Your booking at {bookingSession.location} is confirmed.</Text>
      
      <View style={[styles.appCardMobile, { width: '100%', marginVertical: 16 }]}>
        <Text style={styles.simGroupTitle}>BOOKING DETAILS</Text>
        <View style={[styles.flexRowBetween, { marginVertical: 4 }]}>
          <Text style={{ color: Colors.textMuted }}>Parking Slot:</Text>
          <Text style={{ color: Colors.primary, fontWeight: 'bold' }}>{bookingSession.slot}</Text>
        </View>
        <View style={[styles.flexRowBetween, { marginVertical: 4 }]}>
          <Text style={{ color: Colors.textMuted }}>Duration:</Text>
          <Text style={{ color: Colors.textMain, fontWeight: 'bold' }}>{bookingSession.startTime} - {bookingSession.endTime}</Text>
        </View>
      </View>

      <TouchableOpacity style={styles.btnPrimary} onPress={() => navigateTo('qr_pass')}>
        <Text style={styles.btnPrimaryText}>View Entry Pass</Text>
      </TouchableOpacity>
    </View>
  );

  // 19. QR Pass
  const renderQRPass = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('home_map')}>
          <MaterialIcons name="home" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>Entry Pass</Text>
        <View style={{ width: 24 }} />
      </View>
      <ScrollView contentContainerStyle={[styles.scrollPadding, { alignItems: 'center' }]}>
        <View style={styles.metaBadge}><Text style={styles.metaBadgeText}>BOOKING ID: #SP-98234</Text></View>
        
        {/* Mock QR box */}
        <View style={styles.qrBox}>
          <View style={{ flex: 1, backgroundColor: '#0b1c30', borderRadius: 4, padding: 10, justifyContent: 'center' }}>
            <Text style={{ color: '#fff', fontSize: 9, textAlign: 'center', fontFamily: 'monospace' }}>
              [MOCK QR CODE PATTERN]
            </Text>
          </View>
        </View>

        <Text style={[styles.screenDesc, { textAlign: 'center', paddingHorizontal: 12 }]}>
          Scan this at the entry gate barrier to open the gate automatically.
        </Text>

        <View style={[styles.appCardMobile, { width: '100%', marginVertical: 12 }]}>
          <View style={[styles.flexRowBetween, { marginVertical: 2 }]}>
            <Text style={{ color: Colors.textMuted }}>Parking Lot:</Text>
            <Text style={{ color: Colors.textMain, fontWeight: 'bold' }}>{bookingSession.location}</Text>
          </View>
          <View style={[styles.flexRowBetween, { marginVertical: 2 }]}>
            <Text style={{ color: Colors.textMuted }}>Slot Number:</Text>
            <Text style={{ color: Colors.primary, fontWeight: 'bold' }}>{bookingSession.slot}</Text>
          </View>
        </View>

        <TouchableOpacity style={[styles.btnPrimary, { backgroundColor: Colors.accentGreen }]} onPress={simulateGateScanner}>
          <Text style={styles.btnPrimaryText}>Simulate Gate Entry</Text>
        </TouchableOpacity>
      </ScrollView>
    </View>
  );

  // 20. Gate Entry Opened
  const renderGateEntry = () => (
    <View style={styles.permissionContainer}>
      <MaterialIcons name="toll" size={84} color={Colors.accentGreen} style={{ marginBottom: 12 }} />
      <Text style={styles.onboardTitle}>Gate Opened Successfully</Text>
      <Text style={styles.onboardDesc}>Welcome to SmartPark, Ahmed Khan. Your session has started.</Text>
      
      <View style={[styles.appCardMobile, { width: '100%', marginVertical: 16 }]}>
        <View style={[styles.flexRowBetween, { marginVertical: 3 }]}>
          <Text style={{ color: Colors.textMuted }}>ENTRY TIME:</Text>
          <Text style={styles.textMain}>14:05 PM</Text>
        </View>
        <View style={[styles.flexRowBetween, { marginVertical: 3 }]}>
          <Text style={{ color: Colors.textMuted }}>DESIGNATED SLOT:</Text>
          <Text style={[styles.textMain, { color: Colors.primary, fontWeight: 'bold' }]}>{bookingSession.slot}</Text>
        </View>
      </View>

      <TouchableOpacity style={styles.btnPrimary} onPress={() => navigateTo('route_to_slot')}>
        <Text style={styles.btnPrimaryText}>Open Indoor Map</Text>
      </TouchableOpacity>
    </View>
  );

  // 21. Route to Slot (Indoor Map Navigation)
  const renderRouteToSlot = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('active_timer')}>
          <MaterialIcons name="close" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>Routing to Slot</Text>
        <View style={{ width: 24 }} />
      </View>
      
      {/* Indoor Map visual schematic */}
      <View style={{ flex: 1.5, backgroundColor: Colors.bgDarker, position: 'relative', overflow: 'hidden' }}>
        <View style={styles.mapGridLine} />
        
        {/* Draw a target box */}
        <View style={{ position: 'absolute', top: 140, left: 210, borderColor: Colors.primary, borderWidth: 1.5, padding: 4, borderRadius: 4, backgroundColor: Colors.primaryLight }}>
          <Text style={{ fontSize: 9, color: Colors.primary, fontWeight: 'bold' }}>Slot A-24</Text>
        </View>

        {/* Route dots simulation */}
        <View style={{ position: 'absolute', top: 250, left: 130, width: 6, height: 6, borderRadius: 3, backgroundColor: Colors.primary }} />
        <View style={{ position: 'absolute', top: 200, left: 130, width: 6, height: 6, borderRadius: 3, backgroundColor: Colors.primary }} />
        <View style={{ position: 'absolute', top: 155, left: 130, width: 6, height: 6, borderRadius: 3, backgroundColor: Colors.primary }} />
        <View style={{ position: 'absolute', top: 155, left: 175, width: 6, height: 6, borderRadius: 3, backgroundColor: Colors.primary }} />

        {/* Car navigator indicator */}
        <View style={[styles.routeCarIndicator, { top: carTop, left: carLeft }]}>
          <MaterialIcons name="navigation" size={28} color={Colors.primary} />
        </View>
      </View>

      <View style={[styles.scrollPadding, { backgroundColor: Colors.bgDark }]}>
        <View style={styles.appCardMobile}>
          <View style={styles.flexRowBetween}>
            <Text style={{ fontSize: 11, color: Colors.textMuted }}>{routeProgress}</Text>
            <Text style={{ fontSize: 11, color: Colors.accentGreen, fontWeight: 'bold' }}>Live Tracking</Text>
          </View>
          <Text style={{ fontSize: 14, fontWeight: 'bold', color: '#fff', marginVertical: 6 }}>{routeInstruction}</Text>
          <View style={{ height: 4, backgroundColor: 'rgba(255,255,255,0.08)', borderRadius: 2, overflow: 'hidden' }}>
            <View style={{ height: '100%', width: `${routeBarWidth}%`, backgroundColor: Colors.primary }} />
          </View>
        </View>
      </View>
    </View>
  );

  // 22. Active Timer Screen
  const renderActiveTimer = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <Text style={styles.appHeaderTitle}>Active Parking Timer</Text>
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <View style={styles.timerCircleContainer}>
          <View style={styles.timerCircle}>
            <Text style={{ fontSize: 26, fontWeight: 'bold', color: '#fff' }}>{formatTimer(timerSeconds)}</Text>
            <Text style={styles.statLabel}>Remaining</Text>
          </View>
        </View>

        <View style={styles.appCardMobile}>
          <View style={[styles.flexRowBetween, { marginVertical: 2 }]}>
            <Text style={{ color: Colors.textMuted }}>Parking Lot:</Text>
            <Text style={styles.textMain}>Centaurus Mall P1</Text>
          </View>
          <View style={[styles.flexRowBetween, { marginVertical: 2 }]}>
            <Text style={{ color: Colors.textMuted }}>Assigned Slot:</Text>
            <Text style={[styles.textMain, { color: Colors.primary }]}>{bookingSession.slot || 'Slot A-24'}</Text>
          </View>
          <View style={[styles.flexRowBetween, { marginVertical: 2 }]}>
            <Text style={{ color: Colors.textMuted }}>Cost (Est.):</Text>
            <Text style={{ color: Colors.accentOrange, fontWeight: 'bold' }}>RS. 150</Text>
          </View>
        </View>

        <View style={[styles.flexRow, { marginTop: 24 }]}>
          <TouchableOpacity style={[styles.btnSecondary, { flex: 1, marginRight: 8 }]} onPress={() => navigateTo('route_to_slot')}>
            <Text style={styles.btnSecondaryText}>Find Slot</Text>
          </TouchableOpacity>
          <TouchableOpacity style={[styles.btnPrimary, { flex: 1 }]} onPress={() => {
            setTimerSeconds(prev => prev + 1800); // add 30 mins
            showIslandNotification('Parking Extended 30 mins!');
          }}>
            <Text style={styles.btnPrimaryText}>Extend Time</Text>
          </TouchableOpacity>
        </View>
      </ScrollView>
    </View>
  );

  // 23. Wallet Tab
  const renderWallet = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <Text style={styles.appHeaderTitle}>SmartPark Wallet</Text>
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <View style={styles.walletCard}>
          <Text style={{ color: 'rgba(255,255,255,0.7)', fontSize: 11 }}>TOTAL BALANCE</Text>
          <Text style={{ fontSize: 28, fontWeight: 'bold', color: '#fff', marginVertical: 4 }}>PKR {walletBalance}</Text>
          <Text style={{ color: 'rgba(255,255,255,0.8)', fontSize: 11 }}>Ahmad Khan • Premium Member</Text>
        </View>

        <Text style={styles.simGroupTitle}>Saved Wallet</Text>
        <View style={styles.recentItem}>
          <Text style={styles.textMain}>Easypaisa Wallet (0300****567)</Text>
        </View>

        <Text style={styles.simGroupTitle}>Recent Transactions</Text>
        {bookings.map((b, index) => (
          <View key={index} style={styles.recentItem}>
            <View style={styles.flexRowBetween}>
              <View>
                <Text style={styles.textMain}>{b.location}</Text>
                <Text style={styles.cardSubtitle}>Slot {b.slot} • {b.date}</Text>
              </View>
              <Text style={{ color: Colors.accentOrange, fontWeight: 'bold' }}>- PKR {b.price}</Text>
            </View>
          </View>
        ))}
      </ScrollView>
    </View>
  );

  // 24. Bookings History Tab
  const renderBookingsHistory = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <Text style={styles.appHeaderTitle}>My Bookings</Text>
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <View style={[styles.flexRowBetween, { marginBottom: 12 }]}>
          <TouchableOpacity style={[styles.metaBadge, styles.metaBadgeActive]}><Text style={styles.metaBadgeTextActive}>Upcoming</Text></TouchableOpacity>
          <TouchableOpacity style={styles.metaBadge}><Text style={styles.metaBadgeText}>Completed</Text></TouchableOpacity>
          <TouchableOpacity style={styles.metaBadge}><Text style={styles.metaBadgeText}>Cancelled</Text></TouchableOpacity>
        </View>

        {bookings.map((b, index) => (
          <View key={index} style={styles.zoneCard}>
            <View style={styles.flexRowBetween}>
              <View>
                <Text style={styles.zoneName}>{b.location}</Text>
                <Text style={styles.zoneDesc}>Slot {b.slot} • {b.date}</Text>
                <Text style={{ fontSize: 11, color: Colors.textMuted, marginTop: 4 }}>{b.time}</Text>
              </View>
              <View style={{ alignItems: 'flex-end' }}>
                <Text style={{ 
                  color: b.status === 'upcoming' ? Colors.primary : b.status === 'completed' ? Colors.accentGreen : '#ef4444', 
                  fontWeight: 'bold', 
                  fontSize: 11 
                }}>
                  {b.status.toUpperCase()}
                </Text>
                <Text style={{ color: Colors.textMain, fontWeight: 'bold', fontSize: 12, marginTop: 4 }}>PKR {b.price}</Text>
              </View>
            </View>
          </View>
        ))}
      </ScrollView>
    </View>
  );

  // 25. Profile Tab
  const renderProfile = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <Text style={styles.appHeaderTitle}>My Profile</Text>
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <View style={{ alignItems: 'center', marginVertical: 12 }}>
          <View style={styles.profileAvatar}><Text style={styles.profileAvatarText}>AK</Text></View>
          <Text style={{ fontSize: 18, fontWeight: 'bold', color: '#fff', marginTop: 8 }}>Ahmad Khan</Text>
          <View style={[styles.metaBadge, { backgroundColor: isVip ? Colors.vipDark : Colors.vipGold, borderColor: Colors.vipGold, borderWidth: 1, marginTop: 4 }]}>
            <Text style={{ color: Colors.vipGold, fontSize: 11, fontWeight: 'bold' }}>
              {isVip ? '★ VIP Platinum Member' : 'Premium Member'}
            </Text>
          </View>
        </View>

        <View style={styles.appCardMobile}>
          <View style={[styles.flexRowBetween, { marginVertical: 3 }]}>
            <Text style={{ color: Colors.textMuted }}>Phone Number:</Text>
            <Text style={styles.textMain}>+92 300 1234567</Text>
          </View>
          <View style={[styles.flexRowBetween, { marginVertical: 3 }]}>
            <Text style={{ color: Colors.textMuted }}>Total Reserved Parks:</Text>
            <Text style={styles.textMain}>{bookings.length} Sessions</Text>
          </View>
        </View>

        <TouchableOpacity style={styles.recentItem} onPress={() => navigateTo('manage_vehicles')}>
          <View style={styles.flexRowBetween}>
            <Text style={styles.textMain}>🚗 Manage Fleet</Text>
            <MaterialIcons name="chevron-right" size={20} color={Colors.textMuted} />
          </View>
        </TouchableOpacity>

        <TouchableOpacity style={styles.recentItem} onPress={() => alert('Support Opened')}>
          <View style={styles.flexRowBetween}>
            <Text style={styles.textMain}>🎧 Help & Support</Text>
            <MaterialIcons name="chevron-right" size={20} color={Colors.textMuted} />
          </View>
        </TouchableOpacity>

        <TouchableOpacity style={[styles.btnSecondary, { borderColor: '#ef4444', marginTop: 16 }]} onPress={() => navigateTo('login')}>
          <Text style={{ color: '#ef4444' }}>Log Out</Text>
        </TouchableOpacity>
      </ScrollView>
    </View>
  );

  // 26. Manage Fleet
  const renderManageVehicles = () => (
    <View style={styles.flex1}>
      <View style={styles.appHeader}>
        <TouchableOpacity onPress={() => navigateTo('profile')}>
          <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
        </TouchableOpacity>
        <Text style={styles.appHeaderTitle}>Manage Fleet</Text>
        <TouchableOpacity onPress={() => navigateTo('add_vehicle')}>
          <MaterialIcons name="add" size={24} color={Colors.textSub} />
        </TouchableOpacity>
      </View>
      <ScrollView contentContainerStyle={styles.scrollPadding}>
        <Text style={styles.screenDesc}>Switch between your primary vehicles easily for quick bookings.</Text>
        
        {vehicles.map((veh, index) => (
          <TouchableOpacity 
            key={index} 
            style={[styles.zoneCard, veh.isDefault && styles.zoneCardSelected]}
            onPress={() => {
              setVehicles(prev => prev.map((v, i) => ({ ...v, isDefault: i === index })));
              showIslandNotification(`Default vehicle: ${veh.name}`);
            }}
          >
            <View style={styles.flexRowBetween}>
              <View>
                <Text style={styles.zoneName}>{veh.name}</Text>
                <Text style={styles.zoneDesc}>{veh.plate}</Text>
              </View>
              {veh.isDefault && (
                <View style={[styles.metaBadge, { backgroundColor: Colors.primary, borderColor: 'transparent' }]}>
                  <Text style={{ color: '#fff', fontSize: 10 }}>DEFAULT</Text>
                </View>
              )}
            </View>
          </TouchableOpacity>
        ))}
      </ScrollView>
    </View>
  );

  // 27. Add Vehicle
  const renderAddVehicle = () => {
    const handleSaveVehicle = () => {
      if (!newVehName || !newVehPlate) {
        alert('Please fill out all fields!');
        return;
      }
      setVehicles(prev => [...prev, { name: newVehName, plate: newVehPlate, isDefault: false }]);
      showIslandNotification(`Added: ${newVehName}`);
      setNewVehName('');
      setNewVehPlate('');
      navigateTo('manage_vehicles');
    };

    return (
      <View style={styles.flex1}>
        <View style={styles.appHeader}>
          <TouchableOpacity onPress={() => navigateTo('manage_vehicles')}>
            <MaterialIcons name="arrow-back" size={24} color={Colors.textSub} />
          </TouchableOpacity>
          <Text style={styles.appHeaderTitle}>Add Vehicle</Text>
          <View style={{ width: 24 }} />
        </View>
        <ScrollView contentContainerStyle={styles.scrollPadding}>
          <View style={styles.inputGroup}>
            <Text style={styles.inputLabel}>Vehicle Name</Text>
            <View style={styles.inputWrapper}>
              <TextInput
                style={styles.textInput}
                value={newVehName}
                onChangeText={setNewVehName}
                placeholder="e.g. Corolla / Sportage"
                placeholderTextColor={Colors.textMuted}
              />
            </View>
          </View>

          <View style={styles.inputGroup}>
            <Text style={styles.inputLabel}>License Plate Number</Text>
            <View style={styles.inputWrapper}>
              <TextInput
                style={styles.textInput}
                value={newVehPlate}
                onChangeText={setNewVehPlate}
                placeholder="e.g. LEA-1234"
                placeholderTextColor={Colors.textMuted}
              />
            </View>
          </View>

          <TouchableOpacity style={styles.btnPrimary} onPress={handleSaveVehicle}>
            <Text style={styles.btnPrimaryText}>Save Vehicle</Text>
          </TouchableOpacity>
        </ScrollView>
      </View>
    );
  };

  // --- Bottom tab switcher trigger ---
  const handleBottomTabPress = (tab: string) => {
    if (tab === 'home') navigateTo('home_map');
    if (tab === 'bookings') navigateTo('bookings_history');
    if (tab === 'wallet') navigateTo('wallet');
    if (tab === 'profile') navigateTo('profile');
  };

  // ==========================================
  // VIEWPORT CONTENT SELECTOR
  // ==========================================
  const renderScreenContent = () => {
    switch (activeScreen) {
      case 'splash': return renderSplash();
      case 'onboard1': return renderOnboarding(1);
      case 'onboard2': return renderOnboarding(2);
      case 'onboard3': return renderOnboarding(3);
      case 'login': return renderLogin();
      case 'otp': return renderOTP();
      case 'location_permission': return renderLocationPermission();
      case 'vehicle_type': return renderVehicleType();
      case 'home_map': return renderHomeMap();
      case 'search_dest': return renderSearchDest();
      case 'parking_listing': return renderParkingListing();
      case 'parking_detail': return renderParkingDetail();
      case 'booking_duration': return renderBookingDuration();
      case 'zone_selection': return renderZoneSelection();
      case 'slot_selection': return renderSlotSelection();
      case 'booking_summary': return renderBookingSummary();
      case 'payment_method': return renderPaymentMethod();
      case 'payment_success': return renderPaymentSuccess();
      case 'qr_pass': return renderQRPass();
      case 'gate_entry': return renderGateEntry();
      case 'route_to_slot': return renderRouteToSlot();
      case 'active_timer': return renderActiveTimer();
      case 'wallet': return renderWallet();
      case 'bookings_history': return renderBookingsHistory();
      case 'profile': return renderProfile();
      case 'manage_vehicles': return renderManageVehicles();
      case 'add_vehicle': return renderAddVehicle();
      default: return renderSplash();
    }
  };

  const showBottomNav = ['home_map', 'bookings_history', 'wallet', 'profile'].includes(activeScreen);

  // --- Main Render Layout: Platform-Responsive ---
  const renderMobileView = () => (
    <SafeAreaView style={styles.mobileShell}>
      {/* Dynamic Notification Island */}
      {islandActive && (
        <Animated.View style={[styles.islandBanner, { transform: [{ translateY: islandAnim.interpolate({ inputRange: [0, 1], outputRange: [-80, 0] }) }] }]}>
          <MaterialIcons name="notifications-active" size={18} color={Colors.primary} />
          <Text style={styles.islandBannerText}>{islandText}</Text>
          <TouchableOpacity onPress={dismissNotification}>
            <MaterialIcons name="close" size={16} color="#fff" />
          </TouchableOpacity>
        </Animated.View>
      )}

      {/* Screen Viewport */}
      <View style={styles.mobileViewport}>
        {renderScreenContent()}
      </View>

      {/* Bottom Nav Bar */}
      {showBottomNav && (
        <View style={styles.bottomNav}>
          <TouchableOpacity style={[styles.navItem, activeScreen === 'home_map' && styles.navItemActive]} onPress={() => handleBottomTabPress('home')}>
            <MaterialIcons name="map" size={22} color={activeScreen === 'home_map' ? Colors.primary : Colors.textMuted} />
            <Text style={[styles.navItemText, activeScreen === 'home_map' && { color: Colors.primary }]}>Home</Text>
          </TouchableOpacity>
          <TouchableOpacity style={[styles.navItem, activeScreen === 'bookings_history' && styles.navItemActive]} onPress={() => handleBottomTabPress('bookings')}>
            <MaterialIcons name="schedule" size={22} color={activeScreen === 'bookings_history' ? Colors.primary : Colors.textMuted} />
            <Text style={[styles.navItemText, activeScreen === 'bookings_history' && { color: Colors.primary }]}>Bookings</Text>
          </TouchableOpacity>
          <TouchableOpacity style={[styles.navItem, activeScreen === 'wallet' && styles.navItemActive]} onPress={() => handleBottomTabPress('wallet')}>
            <MaterialIcons name="account-balance-wallet" size={22} color={activeScreen === 'wallet' ? Colors.primary : Colors.textMuted} />
            <Text style={[styles.navItemText, activeScreen === 'wallet' && { color: Colors.primary }]}>Wallet</Text>
          </TouchableOpacity>
          <TouchableOpacity style={[styles.navItem, activeScreen === 'profile' && styles.navItemActive]} onPress={() => handleBottomTabPress('profile')}>
            <MaterialIcons name="person" size={22} color={activeScreen === 'profile' ? Colors.primary : Colors.textMuted} />
            <Text style={[styles.navItemText, activeScreen === 'profile' && { color: Colors.primary }]}>Profile</Text>
          </TouchableOpacity>
        </View>
      )}
    </SafeAreaView>
  );

  // If running on web, render the full developer sandbox workspace!
  if (isWeb && phoneWidth > 1000) {
    return (
      <View style={styles.webContainer}>
        {/* Left Side: Simulator Controls */}
        <View style={styles.webSidePanel}>
          <View style={styles.webPanelHeader}>
            <MaterialIcons name="tune" size={20} color={Colors.primary} />
            <Text style={styles.webPanelTitle}>Simulator Controls</Text>
          </View>
          
          <Text style={styles.simGroupTitle}>IoT triggers</Text>
          <TouchableOpacity style={styles.simBtn} onPress={simulateGateScanner}>
            <MaterialIcons name="toll" size={20} color={Colors.textMuted} style={{ marginRight: 8 }} />
            <Text style={styles.textMain}>Trigger Barrier Entry</Text>
          </TouchableOpacity>
          <TouchableOpacity style={styles.simBtn} onPress={simulate10MinExpiry}>
            <MaterialIcons name="report-problem" size={20} color={Colors.textMuted} style={{ marginRight: 8 }} />
            <Text style={styles.textMain}>Push Expiry Alert (10m)</Text>
          </TouchableOpacity>

          <Text style={styles.simGroupTitle}>User actions</Text>
          <TouchableOpacity style={styles.simBtn} onPress={simulateAddFunds}>
            <MaterialIcons name="account-balance-wallet" size={20} color={Colors.textMuted} style={{ marginRight: 8 }} />
            <Text style={styles.textMain}>Add PKR 500 to Wallet</Text>
          </TouchableOpacity>
          <TouchableOpacity style={styles.simBtn} onPress={toggleVIPStatus}>
            <MaterialIcons name="stars" size={20} color={Colors.textMuted} style={{ marginRight: 8 }} />
            <Text style={styles.textMain}>Toggle VIP Status</Text>
          </TouchableOpacity>

          <Text style={styles.simGroupTitle}>Quick screen jump</Text>
          <ScrollView style={{ flex: 1 }} contentContainerStyle={{ gap: 4 }}>
            {SCREENS_LIST.map(scr => (
              <TouchableOpacity 
                key={scr.id} 
                style={[styles.jumpBtn, activeScreen === scr.id && styles.jumpBtnActive]}
                onPress={() => navigateTo(scr.id)}
              >
                <Text style={[styles.jumpBtnText, activeScreen === scr.id && { color: Colors.primary, fontWeight: 'bold' }]}>{scr.name}</Text>
                <Text style={{ fontSize: 9, color: Colors.textMuted }}>{scr.id}</Text>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </View>

        {/* Center: Smartphone Emulator */}
        <View style={styles.webCenter}>
          <View style={styles.phoneFrame}>
            <View style={styles.phoneOuterBorderGlaze} />
            <View style={styles.phoneInnerContainer}>
              {renderMobileView()}
            </View>
          </View>
        </View>

        {/* Right Side: State Inspector & System Overview */}
        <View style={styles.webSidePanel}>
          <View style={styles.webPanelHeader}>
            <MaterialIcons name="display-settings" size={20} color={Colors.primary} />
            <Text style={styles.webPanelTitle}>State Inspector</Text>
          </View>

          <View style={styles.stateInspectorGrid}>
            <View style={styles.stateCard}>
              <Text style={styles.stateLabel}>ACTIVE SCREEN</Text>
              <Text style={[styles.stateVal, { color: Colors.primary }]}>{activeScreen}</Text>
            </View>
            <View style={styles.stateCard}>
              <Text style={styles.stateLabel}>WALLET BALANCE</Text>
              <Text style={[styles.stateVal, { color: Colors.accentGreenNeon }]}>PKR {walletBalance}</Text>
            </View>
            <View style={styles.stateCard}>
              <Text style={styles.stateLabel}>DEFAULT VEHICLE</Text>
              <Text style={styles.stateVal}>LEA-1234</Text>
            </View>
            <View style={styles.stateCard}>
              <Text style={styles.stateLabel}>SELECTED SLOT</Text>
              <Text style={styles.stateVal}>{bookingSession.slot || 'None'}</Text>
            </View>
          </View>

          <Text style={styles.simGroupTitle}>System Architecture</Text>
          <View style={styles.techDiagram}>
            <View style={[styles.techNode, ['home_map', 'route_to_slot', 'gate_entry'].includes(activeScreen) && styles.techNodeActive]}>
              <Text style={styles.techNodeTitle}>⚡ IoT Edge Layer</Text>
              <Text style={styles.techNodeDesc}>Sensors & gates reporting occupancy data in real-time.</Text>
            </View>
            <View style={styles.techConnector} />
            <View style={[styles.techNode, styles.techNodeActive]}>
              <Text style={styles.techNodeTitle}>☁️ Cloud Backend</Text>
              <Text style={styles.techNodeDesc}>Deducting wallet funds, routing calculations, and DB state sync.</Text>
            </View>
            <View style={styles.techConnector} />
            <View style={[styles.techNode, ['home_map', 'search_dest'].includes(activeScreen) && styles.techNodeActive]}>
              <Text style={styles.techNodeTitle}>🧠 AI Recommendation</Text>
              <Text style={styles.techNodeDesc}>Predictive occupancy guidance and proximity-based suggestions.</Text>
            </View>
          </View>
        </View>
      </View>
    );
  }

  // Standalone Mobile view
  return renderMobileView();
}

// ==========================================
// MOBILE STYLING DEFINITIONS
// ==========================================
const styles = StyleSheet.create({
  textMain: { color: Colors.textMain, fontSize: 14 },
  flex1: { flex: 1 },
  flexRow: { flexDirection: 'row', alignItems: 'center' },
  flexRowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  scrollPadding: { padding: 16, paddingBottom: 80, gap: 12 },
  screenScroll: { flex: 1, backgroundColor: Colors.bgDarker },
  
  mobileShell: {
    flex: 1,
    backgroundColor: Colors.bgDeep,
    position: 'relative'
  },
  mobileViewport: {
    flex: 1,
    backgroundColor: Colors.bgDarker
  },
  bottomNav: {
    height: 64,
    borderTopColor: Colors.borderGlass,
    borderTopWidth: 1,
    flexDirection: 'row',
    justifyContent: 'space-around',
    alignItems: 'center',
    backgroundColor: Colors.bgDark,
    paddingBottom: Platform.OS === 'ios' ? 12 : 4
  },
  navItem: {
    alignItems: 'center',
    justifyContent: 'center',
    flex: 1
  },
  navItemActive: {
    transform: [{ scale: 1.05 }]
  },
  navItemText: {
    fontSize: 10,
    color: Colors.textMuted,
    marginTop: 2
  },
  appHeader: {
    height: 52,
    borderBottomColor: Colors.borderGlass,
    borderBottomWidth: 1,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 16,
    backgroundColor: Colors.bgDark
  },
  appHeaderTitle: {
    fontSize: 15,
    fontWeight: 'bold',
    color: '#fff'
  },
  
  // Splash Screen
  splashContainer: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: Colors.bgDarker,
    gap: 16
  },
  splashLogo: {
    width: 96,
    height: 96,
    borderRadius: 24,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
    elevation: 8,
    shadowColor: Colors.primary,
    shadowOffset: { width: 0, height: 10 },
    shadowOpacity: 0.35,
    shadowRadius: 15
  },
  splashTitle: {
    fontSize: 26,
    fontWeight: '800',
    color: '#fff'
  },
  splashSubtitle: {
    fontSize: 13,
    color: Colors.textSub
  },
  splashVersion: {
    fontSize: 10,
    color: Colors.textMuted,
    marginTop: 80,
    fontFamily: 'monospace'
  },

  // Onboarding
  onboardContainer: {
    flex: 1,
    padding: 16,
    backgroundColor: Colors.bgDarker
  },
  skipBtn: {
    alignSelf: 'flex-end',
    padding: 8
  },
  skipText: {
    color: Colors.textMuted,
    fontSize: 13,
    fontWeight: '600'
  },
  onboardImgContainer: {
    flex: 1.2,
    alignItems: 'center',
    justifyContent: 'center'
  },
  onboardCircle: {
    position: 'absolute',
    width: 180,
    height: 180,
    borderRadius: 90,
    backgroundColor: 'rgba(37, 99, 235, 0.1)'
  },
  onboardIcon: {
    elevation: 10,
    shadowColor: Colors.primary,
    shadowOffset: { width: 0, height: 8 },
    shadowOpacity: 0.3,
    shadowRadius: 12
  },
  onboardContent: {
    flex: 1,
    alignItems: 'center',
    textAlign: 'center',
    gap: 8
  },
  onboardTitle: {
    fontSize: 20,
    fontWeight: '800',
    color: '#fff'
  },
  onboardDesc: {
    fontSize: 13,
    color: Colors.textSub,
    textAlign: 'center',
    lineHeight: 18,
    paddingHorizontal: 8
  },
  onboardFooter: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginTop: 'auto',
    paddingVertical: 12
  },
  onboardDots: {
    flexDirection: 'row',
    gap: 6
  },
  onboardDot: {
    width: 6,
    height: 6,
    borderRadius: 3,
    backgroundColor: 'rgba(255, 255, 255, 0.2)'
  },
  onboardDotActive: {
    backgroundColor: Colors.primary,
    width: 18,
    borderRadius: 4
  },
  onboardNextBtn: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
    elevation: 4,
    shadowColor: Colors.primary,
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 8
  },

  // Login & OTP
  loginHero: {
    alignItems: 'center',
    marginVertical: 24,
    gap: 8
  },
  loginTitle: {
    fontSize: 20,
    fontWeight: '800',
    color: '#fff',
    marginTop: 8
  },
  loginSubtitle: {
    fontSize: 13,
    color: Colors.textMuted,
    textAlign: 'center'
  },
  inputGroup: {
    gap: 6,
    marginBottom: 16
  },
  inputLabel: {
    fontSize: 10,
    fontWeight: '700',
    color: Colors.textMuted,
    textTransform: 'uppercase',
    letterSpacing: 0.5
  },
  inputWrapper: {
    height: 48,
    backgroundColor: Colors.cardBg,
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    borderRadius: 8,
    paddingHorizontal: 12,
    flexDirection: 'row',
    alignItems: 'center'
  },
  phonePrefix: {
    fontSize: 14,
    fontWeight: '600',
    color: Colors.textSub,
    marginRight: 8
  },
  textInput: {
    flex: 1,
    color: '#fff',
    fontSize: 14,
    outlineStyle: 'none'
  } as any,
  btnPrimary: {
    height: 48,
    backgroundColor: Colors.primary,
    borderRadius: 8,
    alignItems: 'center',
    justifyContent: 'center',
    elevation: 4,
    shadowColor: Colors.primary,
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.2,
    shadowRadius: 8,
    marginTop: 8
  },
  btnPrimaryText: {
    color: '#fff',
    fontSize: 14,
    fontWeight: '600'
  },
  btnSecondary: {
    height: 48,
    backgroundColor: Colors.cardBg,
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    borderRadius: 8,
    alignItems: 'center',
    justifyContent: 'center',
    flexDirection: 'row',
    gap: 8
  },
  btnSecondaryText: {
    color: '#fff',
    fontSize: 13,
    fontWeight: '500'
  },
  orText: {
    textAlign: 'center',
    fontSize: 11,
    color: Colors.textMuted,
    marginVertical: 12
  },
  termsText: {
    fontSize: 10,
    color: Colors.textMuted,
    textAlign: 'center',
    lineHeight: 14,
    marginTop: 24
  },
  permissionContainer: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    padding: 24,
    backgroundColor: Colors.bgDarker
  },
  pulseIcon: {
    marginBottom: 24,
    elevation: 8,
    shadowColor: Colors.primary,
    shadowOffset: { width: 0, height: 8 },
    shadowOpacity: 0.35,
    shadowRadius: 15
  },
  screenDesc: {
    fontSize: 12,
    color: Colors.textSub,
    lineHeight: 16
  },
  zoneCard: {
    backgroundColor: Colors.cardBg,
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    borderRadius: 10,
    padding: 14,
    marginVertical: 6
  },
  zoneCardSelected: {
    borderColor: Colors.primary,
    backgroundColor: Colors.primaryLight
  },
  zoneName: {
    fontSize: 14,
    fontWeight: 'bold',
    color: '#fff'
  },
  zoneDesc: {
    fontSize: 11,
    color: Colors.textMuted,
    marginTop: 2
  },

  // Home Map Screen
  mapBg: {
    flex: 1,
    backgroundColor: '#0a1420',
    position: 'relative'
  },
  mapGridLine: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    borderColor: 'rgba(255,255,255,0.015)',
    borderWidth: 1,
    borderStyle: 'dashed'
  },
  mapPin: {
    position: 'absolute',
    alignItems: 'center'
  },
  pinLabel: {
    backgroundColor: '#000',
    borderColor: Colors.primary,
    borderWidth: 1,
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 12,
    elevation: 4,
    shadowColor: '#000',
    shadowOpacity: 0.5,
    shadowRadius: 4
  },
  pinLabelAi: {
    borderColor: Colors.accentGreenNeon
  },
  pinText: {
    color: '#fff',
    fontSize: 9,
    fontWeight: 'bold'
  },
  pinPoint: {
    width: 8,
    height: 8,
    borderRadius: 4,
    backgroundColor: Colors.primary,
    marginTop: 2
  },
  floatingSearch: {
    position: 'absolute',
    top: 10,
    left: 12,
    right: 12,
    zIndex: 10
  },
  mapFloatingCardContainer: {
    position: 'absolute',
    bottom: 12,
    left: 12,
    right: 12,
    zIndex: 10
  },
  mapOverlayCard: {
    backgroundColor: 'rgba(7, 18, 32, 0.95)',
    borderColor: 'rgba(255,255,255,0.12)',
    borderWidth: 1,
    borderRadius: 12,
    padding: 12,
    gap: 8,
    elevation: 8,
    shadowColor: '#000',
    shadowOpacity: 0.4,
    shadowRadius: 10
  },
  cardHeaderTitle: {
    fontSize: 14,
    fontWeight: 'bold',
    color: '#fff'
  },
  cardSubtitle: {
    fontSize: 11,
    color: Colors.textMuted
  },
  occupancyBadge: {
    backgroundColor: 'rgba(255,255,255,0.03)',
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 4
  },
  occupancyText: {
    fontSize: 10,
    color: Colors.accentGreen,
    fontWeight: 'bold'
  },
  categoriesContainer: {
    flexDirection: 'row',
    gap: 8,
    flexWrap: 'wrap',
    marginVertical: 4
  },
  metaBadge: {
    backgroundColor: Colors.cardBg,
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: 15
  },
  metaBadgeActive: {
    backgroundColor: Colors.primaryLight,
    borderColor: Colors.primary
  },
  metaBadgeText: {
    color: Colors.textSub,
    fontSize: 11
  },
  metaBadgeTextActive: {
    color: Colors.primary,
    fontSize: 11,
    fontWeight: 'bold'
  },
  recentItem: {
    borderBottomColor: Colors.borderGlass,
    borderBottomWidth: 1,
    paddingVertical: 12
  },
  detailMapPreview: {
    height: 100,
    borderRadius: 8,
    backgroundColor: Colors.bgDark,
    alignItems: 'center',
    justifyContent: 'center',
    borderColor: Colors.borderGlass,
    borderWidth: 1
  },
  statCardMobile: {
    backgroundColor: Colors.cardBg,
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    borderRadius: 8,
    padding: 10,
    marginBottom: 10
  },
  statLabel: {
    fontSize: 9,
    fontWeight: '700',
    color: Colors.textMuted,
    textTransform: 'uppercase'
  },
  statVal: {
    fontSize: 13,
    fontWeight: 'bold',
    color: '#fff',
    marginTop: 2
  },
  appCardMobile: {
    backgroundColor: Colors.cardBg,
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    borderRadius: 8,
    padding: 12
  },
  slotGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
    marginVertical: 12,
    justifyContent: 'space-between'
  },
  slotBox: {
    width: '23%',
    aspectRatio: 1,
    backgroundColor: Colors.cardBg,
    borderColor: Colors.primaryLight,
    borderWidth: 1,
    borderRadius: 6,
    alignItems: 'center',
    justifyContent: 'center',
    gap: 2
  },
  slotBoxBooked: {
    opacity: 0.35,
    borderColor: 'transparent'
  },
  slotBoxSelected: {
    backgroundColor: Colors.primary,
    borderColor: Colors.primary
  },
  slotText: {
    fontSize: 10,
    fontWeight: 'bold',
    color: Colors.textMain
  },
  slotStatusText: {
    fontSize: 7,
    textTransform: 'uppercase',
    color: Colors.primary
  },
  paymentMethodCard: {
    backgroundColor: Colors.cardBg,
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    borderRadius: 8,
    padding: 12,
    marginVertical: 6
  },
  payLogo: {
    fontSize: 14,
    fontWeight: '800',
    fontStyle: 'italic'
  },
  qrBox: {
    width: 180,
    height: 180,
    backgroundColor: '#fff',
    borderRadius: 8,
    padding: 16,
    marginVertical: 16
  },
  routeCarIndicator: {
    position: 'absolute',
    width: 28,
    height: 28,
    alignItems: 'center',
    justifyContent: 'center'
  },
  timerCircleContainer: {
    alignItems: 'center',
    marginVertical: 24
  },
  timerCircle: {
    width: 140,
    height: 140,
    borderRadius: 70,
    borderColor: Colors.primary,
    borderWidth: 4,
    alignItems: 'center',
    justifyContent: 'center',
    gap: 2,
    shadowColor: Colors.primary,
    shadowOpacity: 0.3,
    shadowRadius: 10,
    elevation: 6
  },
  walletCard: {
    backgroundColor: Colors.primary,
    borderRadius: 12,
    padding: 16,
    elevation: 6,
    shadowColor: Colors.primary,
    shadowOffset: { width: 0, height: 6 },
    shadowOpacity: 0.3,
    shadowRadius: 10,
    marginBottom: 16
  },
  profileAvatar: {
    width: 64,
    height: 64,
    borderRadius: 32,
    backgroundColor: Colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
    borderColor: Colors.borderGlass,
    borderWidth: 2
  },
  profileAvatarText: {
    fontSize: 22,
    fontWeight: 'bold',
    color: '#fff'
  },

  // Dynamic Island notification
  islandBanner: {
    position: 'absolute',
    top: Platform.OS === 'ios' ? 48 : 12,
    left: 12,
    right: 12,
    height: 44,
    backgroundColor: '#000',
    borderRadius: 22,
    paddingHorizontal: 16,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    zIndex: 999,
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    elevation: 10,
    shadowColor: '#000',
    shadowOpacity: 0.5,
    shadowRadius: 8
  },
  islandBannerText: {
    color: '#fff',
    fontSize: 11,
    fontWeight: '600',
    flex: 1,
    marginLeft: 8
  },

  // ==========================================
  // WEB DESKTOP SANDBOX WORKSPACE STYLES
  // ==========================================
  webContainer: {
    flex: 1,
    flexDirection: 'row',
    backgroundColor: Colors.bgDeep,
    height: '100vh',
    width: '100vw',
    overflow: 'hidden'
  } as any,
  webSidePanel: {
    width: 300,
    borderRightWidth: 1,
    borderRightColor: Colors.borderGlass,
    borderLeftWidth: 1,
    borderLeftColor: Colors.borderGlass,
    backgroundColor: Colors.bgDark,
    padding: 16,
    flexDirection: 'column',
    gap: 12
  },
  webPanelHeader: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    borderBottomWidth: 1,
    borderBottomColor: Colors.borderGlass,
    paddingBottom: 8,
    marginBottom: 4
  },
  webPanelTitle: {
    fontSize: 14,
    fontWeight: 'bold',
    color: '#fff'
  },
  webCenter: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: Colors.bgDeep
  },
  phoneFrame: {
    width: 375,
    height: 750,
    borderRadius: 36,
    borderColor: '#000',
    borderWidth: 10,
    backgroundColor: '#000',
    position: 'relative',
    overflow: 'hidden',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 20 },
    shadowOpacity: 0.6,
    shadowRadius: 25,
    elevation: 15
  },
  phoneOuterBorderGlaze: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    borderColor: 'rgba(255,255,255,0.08)',
    borderWidth: 1,
    borderRadius: 26,
    pointerEvents: 'none',
    zIndex: 100
  } as any,
  phoneInnerContainer: {
    flex: 1,
    borderRadius: 26,
    overflow: 'hidden'
  },
  
  // Web specific elements
  simGroupTitle: {
    fontSize: 9,
    fontWeight: '800',
    color: Colors.textMuted,
    textTransform: 'uppercase',
    letterSpacing: 0.5,
    marginTop: 8
  },
  simBtn: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: 'rgba(255,255,255,0.02)',
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    borderRadius: 8,
    padding: 10,
    cursor: 'pointer'
  } as any,
  jumpBtn: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: 6,
    borderRadius: 6
  },
  jumpBtnActive: {
    backgroundColor: Colors.primaryLight
  },
  jumpBtnText: {
    fontSize: 11,
    color: Colors.textSub
  },
  stateInspectorGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8
  },
  stateCard: {
    width: '47%',
    backgroundColor: 'rgba(255,255,255,0.015)',
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    borderRadius: 6,
    padding: 8
  },
  stateLabel: {
    fontSize: 8,
    fontWeight: '700',
    color: Colors.textMuted
  },
  stateVal: {
    fontSize: 11,
    fontWeight: 'bold',
    color: Colors.textMain,
    marginTop: 2
  },
  techDiagram: {
    flexDirection: 'column',
    gap: 4
  },
  techNode: {
    backgroundColor: 'rgba(11, 28, 48, 0.4)',
    borderColor: Colors.borderGlass,
    borderWidth: 1,
    borderRadius: 6,
    padding: 8
  },
  techNodeActive: {
    borderColor: Colors.primary,
    backgroundColor: 'rgba(37, 99, 235, 0.08)'
  },
  techNodeTitle: {
    fontSize: 10,
    fontWeight: 'bold',
    color: '#fff'
  },
  techNodeDesc: {
    fontSize: 8,
    color: Colors.textMuted,
    marginTop: 2,
    lineHeight: 11
  },
  techConnector: {
    height: 12,
    width: 1.5,
    backgroundColor: Colors.borderGlass,
    alignSelf: 'center'
  }
});

// --- Screens Jump Configuration for Sidebar ---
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
