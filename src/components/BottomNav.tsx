import React from 'react';
import { NavTab } from '../types';
import { Icon } from './Icon';

interface BottomNavProps {
  activeTab: NavTab;
  onSelectTab: (tab: NavTab) => void;
  unreadEventsCount: number;
}

export const BottomNav: React.FC<BottomNavProps> = ({
  activeTab,
  onSelectTab,
  unreadEventsCount,
}) => {
  const items: { id: NavTab; label: string; icon: string; badge?: number }[] = [
    { id: 'kamera', label: 'Kamera', icon: 'grid_view' },
    { id: 'live', label: 'Live', icon: 'videocam' },
    { id: 'kejadian', label: 'Kejadian', icon: 'video_library', badge: unreadEventsCount },
    { id: 'pengaturan', label: 'Pengaturan', icon: 'settings' },
  ];

  return (
    <nav
      aria-label="Navigasi utama"
      className="fixed bottom-0 left-1/2 -translate-x-1/2 w-full max-w-[390px] z-30 bg-light-surface-container-low dark:bg-dark-surface-container-low border-t border-light-outline-variant dark:border-dark-outline-variant px-gutter-sm py-gutter-sm"
    >
      <ul className="grid grid-cols-4 items-center gap-gutter-xs">
        {items.map((item) => {
          const isActive = activeTab === item.id;
          return (
            <li key={item.id}>
              <button
                type="button"
                onClick={() => onSelectTab(item.id)}
                aria-current={isActive ? 'page' : undefined}
                className={`relative w-full flex flex-col items-center justify-center gap-gutter-xs py-gutter-xs rounded-md transition-colors duration-state-change ${
                  isActive
                    ? 'text-light-on-surface dark:text-dark-on-surface'
                    : 'text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-on-surface dark:hover:text-dark-on-surface'
                }`}
              >
                <Icon name={item.icon} className="text-[22px]" filled={isActive} />
                <span className="font-label text-label-sm">{item.label}</span>
                {item.badge !== undefined && item.badge > 0 && (
                  <span
                    role="status"
                    aria-label={`${item.badge} kejadian baru`}
                    className="absolute top-0 right-gutter-md inline-flex items-center justify-center min-w-5 h-5 px-gutter-xs rounded-full bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary font-mono text-mono-sm tabular-nums"
                  >
                    <span>{item.badge}</span>
                  </span>
                )}
              </button>
            </li>
          );
        })}
      </ul>
    </nav>
  );
};
