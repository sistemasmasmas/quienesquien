import React, { useState } from 'react';
import { Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { RootStackParamList } from '../navigation/types';
import { CHARACTERS } from '../data/characters';
import { TRAIT_QUESTIONS } from '../data/traits';
import { Character, Trait } from '../game/types';
import { pickRandom } from '../game/aiEngine';
import { CharacterGrid } from '../components/CharacterGrid';
import { PrimaryButton } from '../components/PrimaryButton';
import { ConfirmModal } from '../components/ConfirmModal';
import { CharacterAvatar } from '../components/CharacterAvatar';
import { theme } from '../theme';

type Props = NativeStackScreenProps<RootStackParamList, 'YouGuess'>;

export function YouGuessScreen({ navigation }: Props) {
  const [secret, setSecret] = useState<Character>(() => pickRandom(CHARACTERS));
  const [answers, setAnswers] = useState<Map<Trait, boolean>>(new Map());
  const [eliminated, setEliminated] = useState<Set<string>>(new Set());
  const [guessMode, setGuessMode] = useState(false);
  const [pendingGuess, setPendingGuess] = useState<Character | null>(null);
  const [result, setResult] = useState<'correct' | 'incorrect' | null>(null);

  function askQuestion(trait: Trait) {
    if (answers.has(trait)) return;
    const value = secret.traits[trait];
    setAnswers((prev) => new Map(prev).set(trait, value));
  }

  function toggleEliminate(character: Character) {
    setEliminated((prev) => {
      const next = new Set(prev);
      if (next.has(character.id)) next.delete(character.id);
      else next.add(character.id);
      return next;
    });
  }

  function handleCardPress(character: Character) {
    if (guessMode) {
      setPendingGuess(character);
    } else {
      toggleEliminate(character);
    }
  }

  function confirmGuess() {
    if (!pendingGuess) return;
    setResult(pendingGuess.id === secret.id ? 'correct' : 'incorrect');
    setPendingGuess(null);
    setGuessMode(false);
  }

  function resetGame() {
    setSecret(pickRandom(CHARACTERS));
    setAnswers(new Map());
    setEliminated(new Set());
    setGuessMode(false);
    setPendingGuess(null);
    setResult(null);
  }

  if (result) {
    return (
      <SafeAreaView style={styles.container}>
        <View style={styles.resultContainer}>
          <Text style={styles.resultTitle}>
            {result === 'correct' ? '¡Adivinaste! 🎉' : 'No era ese... 😅'}
          </Text>
          <Text style={styles.resultSubtitle}>El personaje secreto era</Text>
          <CharacterAvatar character={secret} size={100} />
          <Text style={styles.resultName}>{secret.name}</Text>
          <PrimaryButton label="Jugar de nuevo" onPress={resetGame} style={styles.resultButton} />
          <PrimaryButton
            label="Volver al inicio"
            variant="outline"
            onPress={() => navigation.navigate('Home')}
            style={styles.resultButton}
          />
        </View>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={styles.container}>
      <Text style={styles.header}>La máquina eligió un personaje secreto</Text>
      <Text style={styles.subheader}>Toca una pregunta para hacerla</Text>

      <ScrollView horizontal showsHorizontalScrollIndicator={false} style={styles.chipsRow} contentContainerStyle={styles.chipsContent}>
        {TRAIT_QUESTIONS.map(({ trait, label, question }) => {
          const asked = answers.has(trait);
          const answer = answers.get(trait);
          return (
            <Pressable
              key={trait}
              onPress={() => askQuestion(trait)}
              disabled={asked}
              style={[styles.chip, asked && (answer ? styles.chipYes : styles.chipNo)]}
            >
              <Text style={styles.chipLabel}>{label}</Text>
              {asked ? (
                <Text style={styles.chipAnswer}>{answer ? 'Sí' : 'No'}</Text>
              ) : (
                <Text style={styles.chipQuestion} numberOfLines={2}>
                  {question}
                </Text>
              )}
            </Pressable>
          );
        })}
      </ScrollView>

      <CharacterGrid characters={CHARACTERS} eliminatedIds={eliminated} onPressCharacter={handleCardPress} />

      <View style={styles.actions}>
        <PrimaryButton
          label={guessMode ? 'Cancelar' : 'Voy a adivinar'}
          variant={guessMode ? 'outline' : 'secondary'}
          onPress={() => setGuessMode((v) => !v)}
          style={styles.actionButton}
        />
      </View>

      <ConfirmModal
        visible={!!pendingGuess}
        title={`¿Es ${pendingGuess?.name}?`}
        onConfirm={confirmGuess}
        onCancel={() => setPendingGuess(null)}
      />
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: theme.bg,
  },
  header: {
    fontSize: 18,
    fontWeight: '800',
    color: theme.text,
    textAlign: 'center',
    marginTop: 12,
  },
  subheader: {
    fontSize: 13,
    color: theme.muted,
    textAlign: 'center',
    marginTop: 4,
    marginBottom: 8,
  },
  chipsRow: {
    maxHeight: 84,
  },
  chipsContent: {
    paddingHorizontal: 12,
    gap: 8,
  },
  chip: {
    width: 140,
    backgroundColor: theme.bgAlt,
    borderRadius: 12,
    padding: 10,
    justifyContent: 'center',
  },
  chipYes: {
    backgroundColor: theme.success,
  },
  chipNo: {
    backgroundColor: '#5A4A7A',
  },
  chipLabel: {
    color: theme.text,
    fontWeight: '700',
    fontSize: 12,
  },
  chipQuestion: {
    color: theme.muted,
    fontSize: 11,
    marginTop: 2,
  },
  chipAnswer: {
    color: theme.text,
    fontSize: 16,
    fontWeight: '800',
    marginTop: 2,
  },
  actions: {
    paddingHorizontal: 16,
    paddingBottom: 16,
  },
  actionButton: {
    width: '100%',
  },
  resultContainer: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 32,
  },
  resultTitle: {
    fontSize: 26,
    fontWeight: '800',
    color: theme.text,
    textAlign: 'center',
  },
  resultSubtitle: {
    marginTop: 20,
    fontSize: 15,
    color: theme.muted,
  },
  resultName: {
    marginTop: 12,
    fontSize: 20,
    fontWeight: '700',
    color: theme.text,
  },
  resultButton: {
    marginTop: 16,
    width: '100%',
  },
});
