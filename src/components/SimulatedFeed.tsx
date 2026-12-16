import React, { useState } from 'react';
import { Icon } from './Icon';

interface SimulatedFeedProps {
  src: string;
  alt: string;
  zoom?: number;
  lowLight?: boolean;
  flashlight?: boolean;
  isOffline?: boolean;
  showReticle?: boolean;
  className?: string;
}

export const SimulatedFeed: React.FC<SimulatedFeedProps> = ({
  src,
  alt,
  zoom = 1,
  lowLight = false,
  flashlight = false,
  isOffline = false,
  showReticle = false,
  className = '',
}) => {
  const [imgFailed, setImgFailed] = useState(false);

  return (
    <div className={`relative w-full h-full overflow-hidden bg-dark-surface-container-lowest ${className}`}>
      {!imgFailed && !isOffline ? (
        <img
          src={src}
          alt={alt}
          onError={() => setImgFailed(true)}
          style={{
            transform: `scale(${zoom})`,
            filter: lowLight
              ? 'brightness(1.38) contrast(1.18) saturate(0.25)'
              : flashlight
                ? 'brightness(1.22) contrast(1.06)'
                : undefined,
          }}
          className="w-full h-full object-cover transition-transform duration-150 ease-out"
        />
      ) : (
        <div
          style={{ transform: `scale(${zoom})` }}
          className="relative w-full h-full flex flex-col items-center justify-center gap-gutter-xs bg-dark-surface-container-lowest text-dark-on-surface-variant transition-transform duration-150"
        >
          {/* Architectural monochrome grid backdrop */}
          <svg
            className="pointer-events-none absolute inset-0 w-full h-full opacity-20"
            xmlns="http://www.w3.org/2000/svg"
          >
            <defs>
              <pattern id="cctv-grid" width="24" height="24" patternUnits="userSpaceOnUse">
                <path
                  d="M 24 0 L 0 0 0 24"
                  fill="none"
                  stroke="#919095"
                  strokeWidth="0.5"
                />
              </pattern>
            </defs>
            <rect width="100%" height="100%" fill="url(#cctv-grid)" />
          </svg>
          <Icon
            name={isOffline ? 'videocam_off' : 'videocam'}
            className="relative z-10 text-[30px] opacity-65"
          />
          <span className="relative z-10 font-mono text-mono-sm opacity-80">
            {isOffline ? 'KAMERA OFFLINE' : 'UMPAN VIDEO AKTIF'}
          </span>
        </div>
      )}

      {/* Subtle optical vignette & gradient */}
      <div className="pointer-events-none absolute inset-0 bg-gradient-to-t from-dark-surface-container-lowest/90 via-transparent to-dark-surface-container-lowest/60" />

      {/* Flashlight illumination beam overlay */}
      {flashlight && !isOffline && (
        <div
          className="pointer-events-none absolute inset-0 mix-blend-screen"
          style={{
            background:
              'radial-gradient(circle at 50% 45%, rgba(255,255,255,0.28) 0%, rgba(255,255,255,0.06) 45%, transparent 75%)',
          }}
        />
      )}

      {/* Optical crosshair reticle for Live View */}
      {showReticle && !isOffline && (
        <div className="pointer-events-none absolute inset-0 flex items-center justify-center opacity-35">
          <div className="w-16 h-16 border border-dark-outline-variant/60 rounded-sm flex items-center justify-center">
            <div className="w-1.5 h-1.5 rounded-full bg-dark-primary" />
          </div>
        </div>
      )}
    </div>
  );
};
