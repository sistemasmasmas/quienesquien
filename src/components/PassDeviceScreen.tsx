import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { PrimaryButton } from './PrimaryButton';
import { theme } from '../theme';

interface Props {
  title: string;
  message: string;
  buttonLabel?: string;
  onContinue: () => void;
}

export function PassDeviceScreen({ title, message, buttonLabel = 'Continuar', onContinue }: Props) {
  return (
    <View style={styles.container}>
      <Text style={styles.emoji}>📱</Text>
      <Text style={styles.title}>{title}</Text>
      <Text style={styles.message}>{message}</Text>
      <PrimaryButton label={buttonLabel} onPress={onContinue} style={styles.button} />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 32,
  },
  emoji: {
    fontSize: 56,
    marginBottom: 16,
  },
  title: {
    fontSize: 24,
    fontWeight: '800',
    color: theme.text,
    textAlign: 'center',
  },
  message: {
    marginTop: 12,
    fontSize: 15,
    color: theme.muted,
    textAlign: 'center',
    lineHeight: 22,
  },
  button: {
    marginTop: 32,
    width: '100%',
  },
});
