import {
  Cast,
  Clapperboard,
  Film,
  FolderOpen,
  Gamepad2,
  Globe,
  HardDrive,
  Layers,
  Music,
  Play,
  Radio,
  Tv,
} from "lucide-react";

interface AppIconProps {
  iconKey: string;
  appId?: string;
  className?: string;
}

/**
 * Logo aplikasi vektor tajam untuk setiap aplikasi dalam katalog IMRAN TV OS.
 * Menggunakan SVG ringan tanpa aset luaran supaya pantas pada Smart TV / Tanix TX6.
 */
function BrandSvgLogo({ appId, className }: { appId: string; className: string }) {
  switch (appId) {
    case "smarttube": // YouTube TV
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#DC2626" />
          <rect x="9" y="14" width="30" height="20" rx="6" fill="#FFFFFF" />
          <path d="M21 19.5L29.5 24L21 28.5V19.5Z" fill="#DC2626" />
        </svg>
      );

    case "netflix":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#111116" />
          <rect x="2" y="2" width="44" height="44" rx="12" fill="none" stroke="#E11D48" strokeOpacity="0.45" strokeWidth="1.5" />
          <path d="M14 10H20.5V38H14V10Z" fill="#991B1B" />
          <path d="M27.5 10H34V38H27.5V10Z" fill="#B91C1C" />
          <path d="M14 10H20.5L34 38H27.5L14 10Z" fill="#E11D48" />
        </svg>
      );

    case "kodi":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#0E3A5D" />
          <path d="M24 8L30.5 14.5L17.5 27.5L11 21L24 8Z" fill="#38BDF8" />
          <path d="M33.5 17.5L40 24L33.5 30.5L27 24L33.5 17.5Z" fill="#22D3EE" />
          <path d="M24 40L17.5 33.5L24 27L30.5 33.5L24 40Z" fill="#0EA5E9" />
          <path d="M11 27L14.5 23.5L14.5 30.5L11 27Z" fill="#7DD3FC" />
        </svg>
      );

    case "vlc":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#EA580C" />
          <path d="M21 10H27L33.5 31H14.5L21 10Z" fill="#FFFFFF" />
          <path d="M19.3 15.5H28.7L30 19.5H18L19.3 15.5Z" fill="#F97316" />
          <path d="M16.5 24.5H31.5L32.8 28.5H15.2L16.5 24.5Z" fill="#F97316" />
          <rect x="10" y="31" width="28" height="6" rx="2.5" fill="#FFF7ED" />
        </svg>
      );

    case "spotify":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#16A34A" />
          <circle cx="24" cy="24" r="15" fill="#22C55E" />
          <path d="M15 19.5C21 17.5 28 17.8 33.5 20.6" stroke="#052E16" strokeWidth="3" strokeLinecap="round" fill="none" />
          <path d="M16.5 24.8C21.5 23.2 27.3 23.6 31.8 25.9" stroke="#052E16" strokeWidth="2.6" strokeLinecap="round" fill="none" />
          <path d="M18 29.8C22 28.7 26.4 28.9 30 30.7" stroke="#052E16" strokeWidth="2.2" strokeLinecap="round" fill="none" />
        </svg>
      );

    case "disney":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#0B1B4D" />
          <path d="M10 21C16 11 33 10 38 19" stroke="#38BDF8" strokeWidth="2.4" strokeLinecap="round" fill="none" />
          <text
            x="23.5"
            y="32"
            textAnchor="middle"
            fill="#F8FAFC"
            fontSize="16"
            fontWeight="800"
            fontFamily="system-ui, -apple-system, sans-serif"
          >
            D+
          </text>
        </svg>
      );

    case "rtmklik":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#0E7490" />
          <circle cx="24" cy="17" r="4" fill="#67E8F9" />
          <path d="M16.5 17C16.5 12.8 19.8 9.5 24 9.5C28.2 9.5 31.5 12.8 31.5 17" stroke="#A5F3FC" strokeWidth="2" strokeLinecap="round" fill="none" />
          <text
            x="24"
            y="34"
            textAnchor="middle"
            fill="#FFFFFF"
            fontSize="12.5"
            fontWeight="800"
            letterSpacing="0.5"
            fontFamily="system-ui, -apple-system, sans-serif"
          >
            RTM
          </text>
        </svg>
      );

    case "plex":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#18181B" />
          <rect x="2" y="2" width="44" height="44" rx="12" fill="none" stroke="#EAB308" strokeOpacity="0.45" strokeWidth="1.5" />
          <path d="M17 11H24.5L33 24L24.5 37H17L25.5 24L17 11Z" fill="#EAB308" />
        </svg>
      );

    case "files":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#4338CA" />
          <path d="M11 16C11 14.3 12.3 13 14 13H20.5L23.5 17H34C35.7 17 37 18.3 37 20V32C37 33.7 35.7 35 34 35H14C12.3 35 11 33.7 11 32V16Z" fill="#C7D2FE" />
          <rect x="11" y="20" width="26" height="15" rx="3" fill="#EEF2FF" />
          <rect x="16" y="25" width="10" height="2.6" rx="1.3" fill="#4F46E5" />
        </svg>
      );

    case "browser":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#0F766E" />
          <circle cx="24" cy="24" r="13" fill="none" stroke="#5EEAD4" strokeWidth="2.5" />
          <ellipse cx="24" cy="24" rx="6" ry="13" fill="none" stroke="#CCFBF1" strokeWidth="2" />
          <line x1="11" y1="24" x2="37" y2="24" stroke="#CCFBF1" strokeWidth="2" />
          <line x1="13" y1="18" x2="35" y2="18" stroke="#99F6E4" strokeWidth="1.4" />
          <line x1="13" y1="30" x2="35" y2="30" stroke="#99F6E4" strokeWidth="1.4" />
        </svg>
      );

    case "retroarch":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#5B21B6" />
          <path d="M13 18H35V28H31V32H27V28H21V32H17V28H13V18Z" fill="#EDE9FE" />
          <rect x="18" y="21" width="3.5" height="3.5" rx="0.8" fill="#4C1D95" />
          <rect x="26.5" y="21" width="3.5" height="3.5" rx="0.8" fill="#4C1D95" />
          <rect x="15" y="14" width="3.5" height="4" rx="0.8" fill="#C4B5FD" />
          <rect x="29.5" y="14" width="3.5" height="4" rx="0.8" fill="#C4B5FD" />
        </svg>
      );

    case "miracast":
      return (
        <svg viewBox="0 0 48 48" className={className} aria-hidden="true">
          <rect x="2" y="2" width="44" height="44" rx="12" fill="#0369A1" />
          <rect x="10" y="13" width="28" height="20" rx="4" fill="none" stroke="#BAE6FD" strokeWidth="2.5" />
          <path d="M12 31C16 31 19 34 19 38" stroke="#38BDF8" strokeWidth="2.5" strokeLinecap="round" fill="none" />
          <path d="M12 26C19 26 24 31 24 38" stroke="#7DD3FC" strokeWidth="2.5" strokeLinecap="round" fill="none" />
          <circle cx="12.5" cy="36.5" r="2" fill="#FFFFFF" />
        </svg>
      );

    default:
      return null;
  }
}

export function AppIcon({ iconKey, appId, className = "h-6 w-6" }: AppIconProps) {
  if (appId) {
    const brand = BrandSvgLogo({ appId, className });
    if (brand) return brand;
  }

  switch (iconKey) {
    case "play":
      return <Play className={className} />;
    case "film":
      return <Film className={className} />;
    case "hard-drive":
      return <HardDrive className={className} />;
    case "clapperboard":
      return <Clapperboard className={className} />;
    case "music":
      return <Music className={className} />;
    case "tv":
      return <Tv className={className} />;
    case "radio":
      return <Radio className={className} />;
    case "layers":
      return <Layers className={className} />;
    case "folder":
      return <FolderOpen className={className} />;
    case "globe":
      return <Globe className={className} />;
    case "gamepad":
      return <Gamepad2 className={className} />;
    case "cast":
      return <Cast className={className} />;
    default:
      return <Tv className={className} />;
  }
}
