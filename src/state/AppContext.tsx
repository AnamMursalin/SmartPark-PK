import React, { createContext, useState, useEffect } from 'react';

export interface Vehicle {
  name: string;
  plate: string;
  isDefault: boolean;
}

export interface Booking {
  id: string;
  location: string;
  slot: string;
  date: string;
  time: string;
  price: number;
  status: 'upcoming' | 'completed' | 'cancelled';
}

export interface BookingSession {
  location: string;
  address: string;
  startTime: string;
  endTime: string;
  duration: number;
  price: number;
  zone: string;
  slot: string | null;
  vehicleType: string;
}

export interface AppContextType {
  activeScreen: string;
  setActiveScreen: (screen: string) => void;
  walletBalance: number;
  setWalletBalance: React.Dispatch<React.SetStateAction<number>>;
  isVip: boolean;
  setIsVip: (vip: boolean) => void;
  vehicles: Vehicle[];
  setVehicles: React.Dispatch<React.SetStateAction<Vehicle[]>>;
  bookings: Booking[];
  setBookings: React.Dispatch<React.SetStateAction<Booking[]>>;
  bookingSession: BookingSession;
  setBookingSession: React.Dispatch<React.SetStateAction<BookingSession>>;
  timerSeconds: number;
  setTimerSeconds: React.Dispatch<React.SetStateAction<number>>;
  gateOpen: boolean;
  setGateOpen: (open: boolean) => void;
}

export const AppContext = createContext<AppContextType | undefined>(undefined);

export const AppProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [activeScreen, setActiveScreen] = useState('splash');
  const [walletBalance, setWalletBalance] = useState(1250);
  const [isVip, setIsVip] = useState(false);
  const [vehicles, setVehicles] = useState<Vehicle[]>([
    { name: 'White Corolla', plate: 'LEA-1234', isDefault: true },
    { name: 'Blue Honda CD70', plate: 'KBL-5678', isDefault: false },
    { name: 'Black Sportage', plate: 'ICT-9012', isDefault: false }
  ]);
  const [bookings, setBookings] = useState<Booking[]>([
    { id: '#SP-7712', location: 'Dolmen Mall Clifton P1', slot: 'B-12', date: 'Tomorrow, 25 Oct', time: '10:00 AM - 12:00 PM', price: 150, status: 'upcoming' },
    { id: '#SP-6590', location: 'Lucky One Mall - P2', slot: 'C-04', date: 'Oct 24, 2023', time: '02:30 PM - 05:45 PM', price: 350, status: 'completed' },
    { id: '#SP-3261', location: 'Dolmen Mall Clifton P1', slot: 'B-12', date: 'Oct 21, 2023', time: '02:30 PM - 04:30 PM', price: 150, status: 'cancelled' }
  ]);
  const [bookingSession, setBookingSession] = useState<BookingSession>({
    location: 'Centaurus Mall P1',
    address: 'Jinnah Avenue, F-8, Islamabad',
    startTime: '14:00',
    endTime: '16:00',
    duration: 2.0,
    price: 200,
    zone: 'Civilian A',
    slot: null,
    vehicleType: 'car'
  });
  const [timerSeconds, setTimerSeconds] = useState(7200); // 2 Hours
  const [gateOpen, setGateOpen] = useState(false);

  return (
    <AppContext.Provider
      value={{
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
        setTimerSeconds,
        gateOpen,
        setGateOpen
      }}
    >
      {children}
    </AppContext.Provider>
  );
};
