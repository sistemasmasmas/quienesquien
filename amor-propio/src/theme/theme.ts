export const colors = {
  background: '#FBF2E9',
  backgroundAlt: '#F5E7D8',
  card: '#FFFFFF',
  rose: '#C97B63',
  roseDark: '#B0644E',
  plum: '#7A4656',
  plumDark: '#5E3441',
  gold: '#CBA135',
  textPrimary: '#3B2E2A',
  textSecondary: '#7A6A62',
  textOnDark: '#FBF2E9',
  border: '#EAD9C7',
  shadow: 'rgba(122, 70, 86, 0.18)',
};

export const gradients = {
  hero: [colors.rose, colors.plum] as const,
  card: [colors.rose, colors.roseDark] as const,
};

export const spacing = {
  xs: 4,
  sm: 8,
  md: 16,
  lg: 24,
  xl: 32,
  xxl: 48,
};

export const radii = {
  sm: 10,
  md: 16,
  lg: 24,
  xl: 32,
  pill: 999,
};

export const fontFamily = {
  serifRegular: 'Lora_400Regular',
  serifMedium: 'Lora_500Medium',
  serifSemiBold: 'Lora_600SemiBold',
  serifBold: 'Lora_700Bold',
  serifItalic: 'Lora_400Regular_Italic',
  sans: 'NunitoSans_400Regular',
  sansSemiBold: 'NunitoSans_600SemiBold',
  sansBold: 'NunitoSans_800ExtraBold',
};
