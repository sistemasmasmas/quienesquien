import React from 'react';
import { View, StyleSheet } from 'react-native';
import { colors, radii } from '../theme/theme';

interface Props {
  progress: number; // 0..1
  trackColor?: string;
  fillColor?: string;
  height?: number;
}

export function ProgressBar({ progress, trackColor, fillColor, height = 6 }: Props) {
  const pct = Math.max(0, Math.min(1, progress));
  return (
    <View
      style={[
        styles.track,
        { height, borderRadius: height / 2, backgroundColor: trackColor ?? 'rgba(255,255,255,0.3)' },
      ]}
    >
      <View
        style={[
          styles.fill,
          {
            width: `${pct * 100}%`,
            height,
            borderRadius: height / 2,
            backgroundColor: fillColor ?? colors.gold,
          },
        ]}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  track: {
    width: '100%',
    overflow: 'hidden',
  },
  fill: {
    borderRadius: radii.pill,
  },
});
