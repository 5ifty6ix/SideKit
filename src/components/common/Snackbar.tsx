import React, { useEffect } from 'react';

interface SnackbarProps {
  message: string | null;
  onDismiss: () => void;
  duration?: number;
}

export const Snackbar: React.FC<SnackbarProps> = ({ message, onDismiss, duration = 2800 }) => {
  useEffect(() => {
    if (!message) return;
    const timer = setTimeout(() => {
      onDismiss();
    }, duration);
    return () => clearTimeout(timer);
  }, [message, onDismiss, duration]);

  if (!message) return null;

  return (
    <div className="fixed bottom-6 left-1/2 -translate-x-1/2 z-50 pointer-events-auto transition-all animate-bounce-in">
      <div className="bg-[#22201c] text-[#f4f4f1] border border-[#3fb68d]/40 px-4 py-2.5 rounded-xl shadow-xl flex items-center gap-3 max-w-sm text-sm font-medium backdrop-blur-md">
        <span className="w-2 h-2 rounded-full bg-[#3fb68d] shrink-0 animate-pulse" />
        <span className="flex-1">{message}</span>
        <button
          onClick={onDismiss}
          className="text-[#c59292] hover:text-[#f4f4f1] text-xs font-semibold uppercase tracking-wider px-1.5 py-0.5"
        >
          OK
        </button>
      </div>
    </div>
  );
};
