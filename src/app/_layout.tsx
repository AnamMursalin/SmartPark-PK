import { Slot } from 'expo-router';
import { AppProvider } from '@/state/AppContext';

export default function RootLayout() {
  return (
    <AppProvider>
      <Slot />
    </AppProvider>
  );
}
