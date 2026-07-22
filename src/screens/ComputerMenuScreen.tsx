import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { RootStackParamList } from '../navigation/types';
import { PrimaryButton } from '../components/PrimaryButton';
import { theme } from '../theme';

type Props = NativeStackScreenProps<RootStackParamList, 'ComputerMenu'>;

export function ComputerMenuScreen({ navigation }: Props) {
  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.content}>
        <Text style={styles.title}>Vs. la máquina</Text>
        <Text style={styles.subtitle}>Elige quién adivina</Text>

        <View style={styles.buttons}>
          <PrimaryButton label="Tú adivinas" onPress={() => navigation.navigate('YouGuess')} />
          <PrimaryButton
            label="La máquina adivina"
            variant="secondary"
            onPress={() => navigation.navigate('ComputerGuesses')}
            style={styles.buttonSpacing}
          />
        </View>
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: theme.bg,
  },
  content: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 24,
  },
  title: {
    fontSize: 30,
    fontWeight: '800',
    color: theme.text,
  },
  subtitle: {
    marginTop: 8,
    fontSize: 16,
    color: theme.muted,
  },
  buttons: {
    marginTop: 40,
    width: '100%',
  },
  buttonSpacing: {
    marginTop: 16,
  },
});
