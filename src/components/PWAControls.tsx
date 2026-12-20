import React, { useState } from 'react';
import { Download, Share, WifiOff, X } from 'lucide-react';
import { useOnlineStatus, usePWAInstall } from '../hooks/usePWAInstall';

export const PWAInstallButton: React.FC<{
  variant?: 'default' | 'sidebar' | 'subtle';
  className?: string;
}> = ({ variant = 'default', className = '' }) => {
  const { isInstallable, isInstalled, isIOS, install } = usePWAInstall();
  const [showIOSGuide, setShowIOSGuide] = useState(false);

  if (isInstalled) {
    return null;
  }

  const handleClick = async () => {
    if (isInstallable) {
      await install();
    } else if (isIOS) {
      setShowIOSGuide(true);
    }
  };

  if (!isInstallable && !isIOS) {
    return null;
  }

  const buttonCls =
    variant === 'sidebar'
      ? 'w-full h-9 rounded-lg border border-[#F2CFD6] bg-[#FDF2F4] hover:bg-[#FCE6EA] text-[#A80D24] text-[13px] font-medium flex items-center justify-center gap-2 transition-colors duration-150 cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#C8102E]/30'
      : variant === 'subtle'
        ? 'inline-flex items-center gap-1.5 px-3.5 h-9 rounded-lg border border-[#E5E0E2] bg-white hover:bg-[#FDF2F4] hover:border-[#F2CFD6] hover:text-[#A80D24] text-[#43434C] text-xs font-semibold transition-colors whitespace-nowrap shrink-0 cursor-pointer'
        : 'inline-flex items-center gap-2 px-4 h-10 rounded-xl bg-[#C8102E] hover:bg-[#A80D24] text-white text-sm font-semibold shadow-sm transition-colors whitespace-nowrap shrink-0 cursor-pointer';

  return (
    <>
      <button type="button" onClick={handleClick} className={`${buttonCls} ${className}`}>
        {isInstallable ? <Download size={15} /> : <Share size={15} />}
        <span>{isInstallable ? 'Install App' : 'Install on iOS'}</span>
      </button>

      {showIOSGuide && (
        <div
          className="fixed inset-0 z-50 bg-black/45 flex items-center justify-center p-4"
          onClick={() => setShowIOSGuide(false)}
        >
          <div
            className="w-full max-w-sm rounded-2xl bg-white border border-[#EAE5E7] shadow-xl p-6 space-y-4"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-start justify-between gap-3">
              <div>
                <h3 className="text-base font-bold text-[#141416]">Install on iPhone or iPad</h3>
                <p className="text-xs text-[#6B6B76] mt-0.5">Add Blood Donor Finder to your home screen.</p>
              </div>
              <button
                type="button"
                onClick={() => setShowIOSGuide(false)}
                className="p-1.5 rounded-lg text-[#6B6B76] hover:bg-[#F7F5F6] cursor-pointer"
                aria-label="Close"
              >
                <X size={16} />
              </button>
            </div>
            <ol className="text-sm text-[#43434C] space-y-2.5 list-decimal list-inside">
              <li>
                Tap the <strong>Share</strong> button in the Safari toolbar.
              </li>
              <li>
                Scroll down and select <strong>Add to Home Screen</strong>.
              </li>
              <li>
                Tap <strong>Add</strong> to launch it like a native app.
              </li>
            </ol>
            <button
              type="button"
              onClick={() => setShowIOSGuide(false)}
              className="w-full h-10 rounded-xl bg-[#C8102E] hover:bg-[#A80D24] text-white text-sm font-semibold cursor-pointer"
            >
              Got it
            </button>
          </div>
        </div>
      )}
    </>
  );
};

export const OfflineIndicator: React.FC = () => {
  const isOnline = useOnlineStatus();

  if (isOnline) return null;

  return (
    <div
      role="status"
      aria-live="polite"
      className="fixed bottom-4 left-4 right-4 sm:right-auto sm:max-w-sm z-50 flex items-center gap-2.5 rounded-xl bg-[#92400E] text-white px-4 py-2.5 text-xs font-semibold shadow-lg"
    >
      <WifiOff size={15} className="shrink-0" />
      <span>You are offline. Some features may be unavailable until you reconnect.</span>
    </div>
  );
};
