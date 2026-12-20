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
  className?: string;
}

export function AppIcon({ iconKey, className = "h-6 w-6" }: AppIconProps) {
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
