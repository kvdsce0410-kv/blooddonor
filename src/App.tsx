import React, { useEffect, useState } from 'react';
import type { User } from './types';
import { apiRequest, getStoredToken, setStoredToken, UNAUTHORIZED_EVENT } from './lib/api';
import { LoginView, RegisterView, WelcomeView } from './components/AuthViews';
import { DonorDashboard } from './components/DonorDashboard';
import { SeekerDashboard } from './components/SeekerDashboard';
import { AdminDashboard } from './components/AdminDashboard';
import { OfflineIndicator } from './components/PWAControls';

type AuthScreen = 'welcome' | 'login' | 'register';

interface ErrorBoundaryState {
  hasError: boolean;
  message: string;
}

class AppErrorBoundary extends React.Component<{ children: React.ReactNode }, ErrorBoundaryState> {
  state: ErrorBoundaryState = { hasError: false, message: '' };

  static getDerivedStateFromError(error: Error): ErrorBoundaryState {
    return { hasError: true, message: error?.message || 'Unexpected error occurred.' };
  }

  componentDidCatch(error: Error) {
    console.error('UI ErrorBoundary caught:', error);
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="min-h-screen pink-wave-bg flex items-center justify-center p-4">
          <div className="max-w-md w-full bg-white rounded-2xl border border-[#EAE5E7] shadow-lg p-6 text-center space-y-4">
            <h1 className="text-lg font-bold text-[#141416]">Something went wrong</h1>
            <p className="text-sm text-[#6B6B76]">{this.state.message}</p>
            <button
              type="button"
              onClick={() => window.location.reload()}
              className="w-full h-10 rounded-xl bg-[#C8102E] hover:bg-[#A80D24] text-white text-sm font-semibold cursor-pointer"
            >
              Reload Application
            </button>
          </div>
        </div>
      );
    }
    return this.props.children;
  }
}

export function App() {
  const [user, setUser] = useState<User | null>(null);
  const [authScreen, setAuthScreen] = useState<AuthScreen>('welcome');
  const [prefill, setPrefill] = useState<{ email: string; role: string }>({ email: '', role: 'Donor' });
  const [sessionNotice, setSessionNotice] = useState('');
  const [checking, setChecking] = useState(true);

  useEffect(() => {
    const onUnauthorized = () => {
      setUser(null);
      setSessionNotice('Your session has expired. Please sign in again.');
      setAuthScreen('login');
    };
    window.addEventListener(UNAUTHORIZED_EVENT, onUnauthorized);
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, onUnauthorized);
  }, []);

  useEffect(() => {
    const token = getStoredToken();
    if (!token) {
      setChecking(false);
      return;
    }
    apiRequest<{ user: User }>('/api/auth/me')
      .then((res) => setUser(res.user))
      .catch(() => {
        setStoredToken(null);
      })
      .finally(() => setChecking(false));
  }, []);

  const handleLogout = async () => {
    try {
      await apiRequest('/api/auth/logout', { method: 'POST' });
    } catch {
      // ignore network error during logout
    }
    setStoredToken(null);
    setUser(null);
    setSessionNotice('');
    setAuthScreen('login');
  };

  let content: React.ReactNode;
  if (checking) {
    content = (
      <div className="min-h-screen pink-wave-bg flex items-center justify-center p-4">
        <div className="flex items-center gap-3 text-sm font-semibold text-[#9E0F24]">
          <span className="w-4 h-4 rounded-full border-2 border-[#EFC3CC] border-t-[#C8102E] animate-spin" />
          Loading Smart Blood Donor Finder...
        </div>
      </div>
    );
  } else if (user) {
    if (user.role === 'DONOR') {
      content = <DonorDashboard user={user} onUserUpdated={setUser} onLoggedOut={handleLogout} />;
    } else if (user.role === 'SEEKER') {
      content = <SeekerDashboard user={user} onUserUpdated={setUser} onLoggedOut={handleLogout} />;
    } else {
      content = <AdminDashboard user={user} onUserUpdated={setUser} onLoggedOut={handleLogout} />;
    }
  } else if (authScreen === 'login') {
    content = (
      <LoginView
        prefillEmail={prefill.email}
        prefillRole={prefill.role}
        notice={sessionNotice}
        onSuccess={(u) => {
          setSessionNotice('');
          setUser(u);
        }}
        onOpenRegister={() => {
          setSessionNotice('');
          setAuthScreen('register');
        }}
        onBackWelcome={() => {
          setSessionNotice('');
          setAuthScreen('welcome');
        }}
      />
    );
  } else if (authScreen === 'register') {
    content = (
      <RegisterView
        onRegistered={(email, role, autoUser) => {
          setSessionNotice('');
          if (autoUser) {
            setUser(autoUser);
          } else {
            setPrefill({ email, role });
            setSessionNotice('Account created successfully. Please sign in.');
            setAuthScreen('login');
          }
        }}
        onOpenLogin={() => {
          setSessionNotice('');
          setAuthScreen('login');
        }}
        onBackWelcome={() => {
          setSessionNotice('');
          setAuthScreen('welcome');
        }}
      />
    );
  } else {
    content = (
      <WelcomeView
        onOpenLogin={() => {
          setSessionNotice('');
          setAuthScreen('login');
        }}
        onOpenRegister={() => {
          setSessionNotice('');
          setAuthScreen('register');
        }}
      />
    );
  }

  return (
    <AppErrorBoundary>
      {content}
      <OfflineIndicator />
    </AppErrorBoundary>
  );
}

export default App;
