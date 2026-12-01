interface AppIconProps {
  className?: string;
  alt?: string;
  title?: string;
  onClick?: (e: React.MouseEvent) => void;
}

export const APP_ICON_URL = '/app-icon.jpg';

export function AppIcon({
  className = 'w-10 h-10 rounded-xl',
  alt = 'أيقونة تطبيق رفيق القرآن',
  title,
  onClick,
}: AppIconProps) {
  const content = (
    <span
      title={title}
      onClick={onClick}
      className={`inline-flex items-center justify-center overflow-hidden bg-[#0B4F44] border border-[#D4AF37]/50 shadow-sm shrink-0 ${
        onClick ? 'cursor-pointer hover:opacity-90 active:scale-95 transition-transform' : ''
      } ${className}`}
    >
      <img
        src={APP_ICON_URL}
        alt={alt}
        className="w-full h-full object-cover"
      />
    </span>
  );

  return content;
}
