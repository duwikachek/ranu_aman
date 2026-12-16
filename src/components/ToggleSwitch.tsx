import React from 'react';

interface ToggleSwitchProps {
  checked: boolean;
  onChange: (next: boolean) => void;
  label: string;
}

export const ToggleSwitch: React.FC<ToggleSwitchProps> = ({ checked, onChange, label }) => {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={label}
      onClick={() => onChange(!checked)}
      className={`shrink-0 relative inline-flex h-7 w-12 items-center rounded-full transition-colors duration-state-change ease-state-change focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-outline dark:focus-visible:ring-dark-outline ${
        checked
          ? 'bg-light-primary dark:bg-dark-primary'
          : 'bg-light-surface-container-highest dark:bg-dark-surface-container-highest border border-light-outline-variant dark:border-dark-outline-variant'
      }`}
    >
      <span
        className={`inline-block h-5 w-5 rounded-full transition-transform duration-state-change ease-state-change ${
          checked
            ? 'translate-x-6 bg-light-on-primary dark:bg-dark-on-primary'
            : 'translate-x-1 bg-light-on-surface-variant dark:bg-dark-on-surface-variant'
        }`}
      />
    </button>
  );
};
