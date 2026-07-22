import React, { useCallback, useState } from 'react';
import {
  FlatList,
  Pressable,
  StatusBar,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useNavigation } from '@react-navigation/native';
import type { NativeStackNavigationProp } from '@react-navigation/native-stack';

import { capsulas, TOTAL_CAPSULAS, getCapsula } from '../data/capsulas';
import { getLastCapsula, getReadCapsulas } from '../data/progress';
import { CapsulaCard } from '../components/CapsulaCard';
import { ProgressBar } from '../components/ProgressBar';
import { colors, fontFamily, spacing, radii } from '../theme/theme';
import type { RootStackParamList } from '../navigation/types';

type Nav = NativeStackNavigationProp<RootStackParamList, 'Home'>;

export function HomeScreen() {
  const navigation = useNavigation<Nav>();
  const insets = useSafeAreaInsets();
  const [readSet, setReadSet] = useState<Set<number>>(new Set());
  const [lastCapsula, setLastCapsulaState] = useState<number | null>(null);

  const refresh = useCallback(async () => {
    const [read, last] = await Promise.all([getReadCapsulas(), getLastCapsula()]);
    setReadSet(new Set(read));
    setLastCapsulaState(last);
  }, []);

  React.useEffect(() => {
    const unsubscribe = navigation.addListener('focus', refresh);
    return unsubscribe;
  }, [navigation, refresh]);

  const openCapsula = (number: number) => navigation.navigate('Reader', { number });

  const continueCapsula = lastCapsula ? getCapsula(lastCapsula) : undefined;
  const progress = readSet.size / TOTAL_CAPSULAS;

  return (
    <View style={styles.container}>
      <StatusBar barStyle="light-content" />
      <FlatList
        data={capsulas}
        keyExtractor={(item) => String(item.number)}
        numColumns={2}
        columnWrapperStyle={styles.row}
        contentContainerStyle={{ paddingBottom: insets.bottom + spacing.xl }}
        ListHeaderComponent={
          <>
            <LinearGradient
              colors={[colors.rose, colors.plum]}
              start={{ x: 0, y: 0 }}
              end={{ x: 1, y: 1 }}
              style={[styles.hero, { paddingTop: insets.top + spacing.lg }]}
            >
              <Text style={styles.eyebrow}>UN LIBRO DE SARA ESPEJO CAPUOZZO</Text>
              <Text style={styles.heroTitle}>50 Cápsulas{'\n'}de Amor Propio</Text>
              <Text style={styles.heroSubtitle}>
                Pequeñas dosis de reflexión para reencontrarte contigo, capítulo a capítulo.
              </Text>

              <View style={styles.progressRow}>
                <ProgressBar progress={progress} />
                <Text style={styles.progressLabel}>
                  {readSet.size} de {TOTAL_CAPSULAS} leídas
                </Text>
              </View>
            </LinearGradient>

            {continueCapsula ? (
              <Pressable
                onPress={() => openCapsula(continueCapsula.number)}
                style={({ pressed }) => [
                  styles.continueCard,
                  pressed && styles.cardPressed,
                ]}
              >
                <View style={styles.continueBadge}>
                  <Text style={styles.continueBadgeText}>{continueCapsula.number}</Text>
                </View>
                <View style={styles.continueTextWrap}>
                  <Text style={styles.continueEyebrow}>Continuar leyendo</Text>
                  <Text style={styles.continueTitle} numberOfLines={2}>
                    {continueCapsula.title}
                  </Text>
                </View>
                <Text style={styles.continueArrow}>›</Text>
              </Pressable>
            ) : null}

            <Text style={styles.sectionTitle}>Todas las cápsulas</Text>
          </>
        }
        renderItem={({ item }) => (
          <CapsulaCard
            number={item.number}
            title={item.title}
            read={readSet.has(item.number)}
            onPress={() => openCapsula(item.number)}
          />
        )}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: colors.background,
  },
  hero: {
    paddingHorizontal: spacing.lg,
    paddingBottom: spacing.xl,
    borderBottomLeftRadius: radii.xl,
    borderBottomRightRadius: radii.xl,
    marginBottom: spacing.lg,
  },
  eyebrow: {
    fontFamily: fontFamily.sansBold,
    fontSize: 11,
    letterSpacing: 1.5,
    color: 'rgba(251,242,233,0.75)',
    marginBottom: spacing.sm,
  },
  heroTitle: {
    fontFamily: fontFamily.serifBold,
    fontSize: 34,
    lineHeight: 40,
    color: colors.textOnDark,
  },
  heroSubtitle: {
    fontFamily: fontFamily.sans,
    fontSize: 14.5,
    lineHeight: 21,
    color: 'rgba(251,242,233,0.9)',
    marginTop: spacing.md,
    maxWidth: 320,
  },
  progressRow: {
    marginTop: spacing.lg,
  },
  progressLabel: {
    fontFamily: fontFamily.sans,
    fontSize: 12.5,
    color: 'rgba(251,242,233,0.85)',
    marginTop: spacing.sm,
  },
  continueCard: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: colors.card,
    marginHorizontal: spacing.lg,
    borderRadius: radii.lg,
    padding: spacing.md,
    marginBottom: spacing.lg,
    shadowColor: colors.shadow,
    shadowOffset: { width: 0, height: 6 },
    shadowOpacity: 1,
    shadowRadius: 14,
    elevation: 3,
  },
  cardPressed: {
    opacity: 0.8,
  },
  continueBadge: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: colors.plum,
    alignItems: 'center',
    justifyContent: 'center',
    marginRight: spacing.md,
  },
  continueBadgeText: {
    color: colors.textOnDark,
    fontFamily: fontFamily.serifBold,
    fontSize: 17,
  },
  continueTextWrap: {
    flex: 1,
  },
  continueEyebrow: {
    fontFamily: fontFamily.sansBold,
    fontSize: 11,
    letterSpacing: 0.5,
    color: colors.rose,
    marginBottom: 2,
  },
  continueTitle: {
    fontFamily: fontFamily.serifSemiBold,
    fontSize: 15,
    color: colors.textPrimary,
    lineHeight: 20,
  },
  continueArrow: {
    fontSize: 28,
    color: colors.textSecondary,
    marginLeft: spacing.sm,
  },
  sectionTitle: {
    fontFamily: fontFamily.serifSemiBold,
    fontSize: 18,
    color: colors.textPrimary,
    marginHorizontal: spacing.lg,
    marginBottom: spacing.md,
  },
  row: {
    gap: spacing.md,
    paddingHorizontal: spacing.lg,
    marginBottom: spacing.md,
  },
});
