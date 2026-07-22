import React, { useEffect, useMemo, useRef } from 'react';
import {
  Pressable,
  ScrollView,
  StatusBar,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useNavigation, useRoute } from '@react-navigation/native';
import type { NativeStackNavigationProp } from '@react-navigation/native-stack';
import type { RouteProp } from '@react-navigation/native';

import { getCapsula, TOTAL_CAPSULAS } from '../data/capsulas';
import { markCapsulaRead, setLastCapsula } from '../data/progress';
import { ProgressBar } from '../components/ProgressBar';
import { colors, fontFamily, spacing, radii } from '../theme/theme';
import type { RootStackParamList } from '../navigation/types';

type Nav = NativeStackNavigationProp<RootStackParamList, 'Reader'>;
type Rt = RouteProp<RootStackParamList, 'Reader'>;

export function ReaderScreen() {
  const navigation = useNavigation<Nav>();
  const route = useRoute<Rt>();
  const insets = useSafeAreaInsets();
  const scrollRef = useRef<ScrollView>(null);

  const { number } = route.params;
  const capsula = useMemo(() => getCapsula(number), [number]);

  useEffect(() => {
    markCapsulaRead(number);
    setLastCapsula(number);
    scrollRef.current?.scrollTo({ y: 0, animated: false });
  }, [number]);

  if (!capsula) return null;

  const hasPrev = number > 1;
  const hasNext = number < TOTAL_CAPSULAS;

  const goTo = (n: number) => navigation.setParams({ number: n });

  return (
    <View style={styles.container}>
      <StatusBar barStyle="dark-content" />
      <View style={[styles.topBar, { paddingTop: insets.top + spacing.sm }]}>
        <Pressable hitSlop={12} onPress={() => navigation.goBack()} style={styles.backButton}>
          <Text style={styles.backIcon}>‹</Text>
        </Pressable>
        <Text style={styles.topBarLabel}>Cápsula {number} de {TOTAL_CAPSULAS}</Text>
        <View style={styles.backButton} />
      </View>

      <ScrollView
        ref={scrollRef}
        contentContainerStyle={[
          styles.content,
          { paddingBottom: insets.bottom + 120 },
        ]}
      >
        <Text style={styles.eyebrow}>CÁPSULA {number}</Text>
        <Text style={styles.title}>{capsula.title}</Text>
        <View style={styles.divider} />

        {capsula.blocks.map((block, idx) =>
          block.type === 'heading' ? (
            <Text key={idx} style={styles.heading}>
              {block.text}
            </Text>
          ) : (
            <Text key={idx} style={styles.paragraph}>
              {block.text}
            </Text>
          )
        )}
      </ScrollView>

      <View style={[styles.bottomBar, { paddingBottom: insets.bottom + spacing.sm }]}>
        <ProgressBar
          progress={number / TOTAL_CAPSULAS}
          trackColor={colors.border}
          fillColor={colors.rose}
          height={3}
        />
        <View style={styles.navRow}>
          <Pressable
            disabled={!hasPrev}
            onPress={() => goTo(number - 1)}
            style={({ pressed }) => [
              styles.navButton,
              !hasPrev && styles.navButtonDisabled,
              pressed && hasPrev && styles.navButtonPressed,
            ]}
          >
            <Text style={[styles.navButtonText, !hasPrev && styles.navButtonTextDisabled]}>
              ‹  Anterior
            </Text>
          </Pressable>
          <Pressable
            disabled={!hasNext}
            onPress={() => goTo(number + 1)}
            style={({ pressed }) => [
              styles.navButton,
              styles.navButtonPrimary,
              !hasNext && styles.navButtonDisabled,
              pressed && hasNext && styles.navButtonPressed,
            ]}
          >
            <Text style={[styles.navButtonTextPrimary, !hasNext && styles.navButtonTextDisabled]}>
              Siguiente  ›
            </Text>
          </Pressable>
        </View>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: colors.background,
  },
  topBar: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: spacing.md,
    paddingBottom: spacing.sm,
    backgroundColor: colors.background,
    borderBottomWidth: StyleSheet.hairlineWidth,
    borderBottomColor: colors.border,
  },
  backButton: {
    width: 36,
    height: 36,
    alignItems: 'center',
    justifyContent: 'center',
  },
  backIcon: {
    fontSize: 28,
    color: colors.plum,
    marginTop: -2,
  },
  topBarLabel: {
    fontFamily: fontFamily.sansSemiBold,
    fontSize: 13,
    color: colors.textSecondary,
    letterSpacing: 0.3,
  },
  content: {
    paddingHorizontal: spacing.lg,
    paddingTop: spacing.lg,
  },
  eyebrow: {
    fontFamily: fontFamily.sansBold,
    fontSize: 12,
    letterSpacing: 1.5,
    color: colors.rose,
    marginBottom: spacing.sm,
  },
  title: {
    fontFamily: fontFamily.serifBold,
    fontSize: 27,
    lineHeight: 34,
    color: colors.textPrimary,
  },
  divider: {
    height: 3,
    width: 48,
    borderRadius: 2,
    backgroundColor: colors.gold,
    marginVertical: spacing.lg,
  },
  heading: {
    fontFamily: fontFamily.serifSemiBold,
    fontSize: 18,
    color: colors.plum,
    marginTop: spacing.lg,
    marginBottom: spacing.sm,
    lineHeight: 25,
  },
  paragraph: {
    fontFamily: fontFamily.serifRegular,
    fontSize: 16.5,
    lineHeight: 27,
    color: colors.textPrimary,
    marginBottom: spacing.md,
  },
  bottomBar: {
    position: 'absolute',
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: colors.background,
    paddingHorizontal: spacing.lg,
    paddingTop: spacing.sm,
    borderTopWidth: StyleSheet.hairlineWidth,
    borderTopColor: colors.border,
  },
  navRow: {
    flexDirection: 'row',
    gap: spacing.sm,
    marginTop: spacing.sm,
  },
  navButton: {
    flex: 1,
    paddingVertical: 13,
    borderRadius: radii.pill,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: colors.backgroundAlt,
  },
  navButtonPrimary: {
    backgroundColor: colors.plum,
  },
  navButtonDisabled: {
    opacity: 0.4,
  },
  navButtonPressed: {
    opacity: 0.8,
  },
  navButtonText: {
    fontFamily: fontFamily.sansSemiBold,
    fontSize: 14.5,
    color: colors.textPrimary,
  },
  navButtonTextPrimary: {
    fontFamily: fontFamily.sansSemiBold,
    fontSize: 14.5,
    color: colors.textOnDark,
  },
  navButtonTextDisabled: {
    color: colors.textSecondary,
  },
});
