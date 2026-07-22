import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { RootStackParamList } from '../navigation/types';
import { PrimaryButton } from '../components/PrimaryButton';
import { theme } from '../theme';

type Props = NativeStackScreenProps<RootStackParamList, 'Home'>;

export function HomeScreen({ navigation }: Props) {
  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.content}>
        <Text style={styles.title}>¿Quién es Quién?</Text>
        <Text style={styles.subtitle}>Adivina el personaje secreto con preguntas de sí o no</Text>

        <View style={styles.buttons}>
          <PrimaryButton
            label="Jugar en el mismo celular"
            onPress={() => navigation.navigate('Local')}
          />
          <PrimaryButton
            label="Jugar contra la máquina"
            variant="secondary"
            onPress={() => navigation.navigate('ComputerMenu')}
            style={styles.buttonSpacing}
          />
          <PrimaryButton
            label="Cómo jugar"
            variant="outline"
            onPress={() => navigation.navigate('HowToPlay')}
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
    fontSize: 36,
    fontWeight: '800',
    color: theme.text,
    textAlign: 'center',
  },
  subtitle: {
    marginTop: 12,
    fontSize: 16,
    color: theme.muted,
    textAlign: 'center',
  },
  buttons: {
    marginTop: 48,
    width: '100%',
  },
  buttonSpacing: {
    marginTop: 16,
  },
});
