import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { colors, fontFamily, radii, spacing } from '../theme/theme';

interface Props {
  number: number;
  title: string;
  read: boolean;
  onPress: () => void;
}

export function CapsulaCard({ number, title, read, onPress }: Props) {
  return (
    <Pressable
      onPress={onPress}
      style={({ pressed }) => [
        styles.card,
        read && styles.cardRead,
        pressed && styles.cardPressed,
      ]}
    >
      <View style={styles.numberRow}>
        <Text style={[styles.number, read && styles.numberRead]}>{number}</Text>
        {read ? (
          <View style={styles.badge}>
            <Text style={styles.badgeText}>✓</Text>
          </View>
        ) : null}
      </View>
      <Text style={styles.title} numberOfLines={3}>
        {title}
      </Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  card: {
    flex: 1,
    backgroundColor: colors.card,
    borderRadius: radii.lg,
    padding: spacing.md,
    minHeight: 132,
    justifyContent: 'space-between',
    shadowColor: colors.shadow,
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 1,
    shadowRadius: 10,
    elevation: 2,
    borderWidth: 1,
    borderColor: colors.border,
  },
  cardRead: {
    backgroundColor: colors.backgroundAlt,
  },
  cardPressed: {
    opacity: 0.75,
    transform: [{ scale: 0.98 }],
  },
  numberRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  number: {
    fontFamily: fontFamily.serifBold,
    fontSize: 26,
    color: colors.plum,
  },
  numberRead: {
    color: colors.rose,
  },
  badge: {
    width: 20,
    height: 20,
    borderRadius: 10,
    backgroundColor: colors.gold,
    alignItems: 'center',
    justifyContent: 'center',
  },
  badgeText: {
    color: colors.card,
    fontSize: 12,
    fontFamily: fontFamily.sansBold,
  },
  title: {
    fontFamily: fontFamily.sans,
    fontSize: 13.5,
    lineHeight: 18,
    color: colors.textPrimary,
    marginTop: spacing.sm,
  },
});
