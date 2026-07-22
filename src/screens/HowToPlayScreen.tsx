import React from 'react';
import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { RootStackParamList } from '../navigation/types';
import { PrimaryButton } from '../components/PrimaryButton';
import { theme } from '../theme';

type Props = NativeStackScreenProps<RootStackParamList, 'HowToPlay'>;

const SECTIONS = [
  {
    title: '2 jugadores en el mismo celular',
    body:
      'Cada jugador elige en privado un personaje secreto (se pasa el celular entre turnos). ' +
      'Por turnos, hacen preguntas de sí o no en voz alta y van descartando personajes del tablero ' +
      'tocándolos. Cuando estés seguro, toca un personaje para adivinar.',
  },
  {
    title: 'Tú adivinas (vs. la máquina)',
    body:
      'La máquina elige un personaje secreto. Toca las preguntas para hacérselas y descarta ' +
      'personajes del tablero según las respuestas. Cuando estés listo, toca un personaje para adivinar.',
  },
  {
    title: 'La máquina adivina (vs. la máquina)',
    body:
      'Eliges tu personaje secreto. La máquina te hará preguntas eligiendo siempre la más útil, ' +
      'y al final intentará adivinar tu personaje.',
  },
];

export function HowToPlayScreen({ navigation }: Props) {
  return (
    <SafeAreaView style={styles.container}>
      <ScrollView contentContainerStyle={styles.content}>
        <Text style={styles.title}>Cómo jugar</Text>
        {SECTIONS.map((section) => (
          <View key={section.title} style={styles.section}>
            <Text style={styles.sectionTitle}>{section.title}</Text>
            <Text style={styles.sectionBody}>{section.body}</Text>
          </View>
        ))}
        <PrimaryButton label="Volver" onPress={() => navigation.goBack()} style={styles.button} />
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: theme.bg,
  },
  content: {
    padding: 24,
  },
  title: {
    fontSize: 28,
    fontWeight: '800',
    color: theme.text,
    marginBottom: 16,
  },
  section: {
    marginBottom: 20,
  },
  sectionTitle: {
    fontSize: 18,
    fontWeight: '700',
    color: theme.secondary,
    marginBottom: 6,
  },
  sectionBody: {
    fontSize: 15,
    lineHeight: 22,
    color: theme.muted,
  },
  button: {
    marginTop: 12,
  },
});
