import React, { useEffect, useState } from 'react';
import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { RootStackParamList } from '../navigation/types';
import { CHARACTERS } from '../data/characters';
import { ALL_TRAITS, TRAIT_QUESTIONS } from '../data/traits';
import { Character, Trait } from '../game/types';
import { bestTrait, filterByAnswer, pickRandom } from '../game/aiEngine';
import { CharacterGrid } from '../components/CharacterGrid';
import { PrimaryButton } from '../components/PrimaryButton';
import { CharacterAvatar } from '../components/CharacterAvatar';
import { theme } from '../theme';

type Props = NativeStackScreenProps<RootStackParamList, 'ComputerGuesses'>;

type Phase = 'pick' | 'asking' | 'result';

interface LogEntry {
  question: string;
  answer: boolean;
}

export function ComputerGuessesScreen({ navigation }: Props) {
  const [phase, setPhase] = useState<Phase>('pick');
  const [secret, setSecret] = useState<Character | null>(null);
  const [candidates, setCandidates] = useState<Character[]>(CHARACTERS);
  const [askedTraits, setAskedTraits] = useState<Set<Trait>>(new Set());
  const [log, setLog] = useState<LogEntry[]>([]);
  const [guess, setGuess] = useState<Character | null>(null);

  const currentTrait = phase === 'asking' ? bestTrait(candidates, askedTraits, ALL_TRAITS) : null;

  useEffect(() => {
    if (phase !== 'asking') return;
    if (candidates.length <= 1 || (!currentTrait && log.length > 0)) {
      const finalGuess = candidates.length > 0 ? pickRandom(candidates) : pickRandom(CHARACTERS);
      setGuess(finalGuess);
      setPhase('result');
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [candidates, askedTraits, phase]);

  function pickSecret(character: Character) {
    setSecret(character);
    setCandidates(CHARACTERS);
    setAskedTraits(new Set());
    setLog([]);
    setGuess(null);
    setPhase('asking');
  }

  function handleAnswer(answer: boolean) {
    if (!currentTrait) return;
    const question = TRAIT_QUESTIONS.find((q) => q.trait === currentTrait)!;
    const filtered = filterByAnswer(candidates, currentTrait, answer);
    setLog((prev) => [...prev, { question: question.question, answer }]);
    setAskedTraits((prev) => new Set(prev).add(currentTrait));
    setCandidates(filtered.length > 0 ? filtered : candidates);
  }

  function resetGame() {
    setPhase('pick');
    setSecret(null);
    setCandidates(CHARACTERS);
    setAskedTraits(new Set());
    setLog([]);
    setGuess(null);
  }

  if (phase === 'pick') {
    return (
      <SafeAreaView style={styles.container}>
        <Text style={styles.header}>Elige tu personaje secreto</Text>
        <Text style={styles.subheader}>La máquina intentará adivinarlo</Text>
        <CharacterGrid characters={CHARACTERS} onPressCharacter={pickSecret} />
      </SafeAreaView>
    );
  }

  if (phase === 'result' && secret && guess) {
    const correct = guess.id === secret.id;
    return (
      <SafeAreaView style={styles.container}>
        <View style={styles.resultContainer}>
          <Text style={styles.resultTitle}>
            {correct ? '¡La máquina adivinó! 🤖' : 'La máquina falló 🎉'}
          </Text>
          <View style={styles.resultRow}>
            <View style={styles.resultCol}>
              <Text style={styles.resultLabel}>La máquina dijo</Text>
              <CharacterAvatar character={guess} size={80} />
              <Text style={styles.resultName}>{guess.name}</Text>
            </View>
            <View style={styles.resultCol}>
              <Text style={styles.resultLabel}>Tu secreto era</Text>
              <CharacterAvatar character={secret} size={80} />
              <Text style={styles.resultName}>{secret.name}</Text>
            </View>
          </View>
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
      <Text style={styles.header}>La máquina está pensando...</Text>

      {log.length > 0 && (
        <ScrollView style={styles.log} contentContainerStyle={styles.logContent}>
          {log.map((entry, index) => (
            <Text key={index} style={styles.logEntry}>
              {entry.question} <Text style={styles.logAnswer}>{entry.answer ? 'Sí' : 'No'}</Text>
            </Text>
          ))}
        </ScrollView>
      )}

      {currentTrait && (
        <View style={styles.questionBox}>
          <Text style={styles.questionText}>
            {TRAIT_QUESTIONS.find((q) => q.trait === currentTrait)?.question}
          </Text>
          <View style={styles.answerButtons}>
            <PrimaryButton label="No" variant="outline" onPress={() => handleAnswer(false)} style={styles.answerButton} />
            <PrimaryButton label="Sí" onPress={() => handleAnswer(true)} style={styles.answerButton} />
          </View>
        </View>
      )}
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
  log: {
    flex: 1,
    marginTop: 12,
  },
  logContent: {
    paddingHorizontal: 20,
    gap: 8,
  },
  logEntry: {
    color: theme.muted,
    fontSize: 14,
  },
  logAnswer: {
    color: theme.text,
    fontWeight: '700',
  },
  questionBox: {
    padding: 24,
  },
  questionText: {
    fontSize: 20,
    fontWeight: '700',
    color: theme.text,
    textAlign: 'center',
    marginBottom: 20,
  },
  answerButtons: {
    flexDirection: 'row',
    gap: 12,
  },
  answerButton: {
    flex: 1,
  },
  resultContainer: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 32,
  },
  resultTitle: {
    fontSize: 24,
    fontWeight: '800',
    color: theme.text,
    textAlign: 'center',
    marginBottom: 24,
  },
  resultRow: {
    flexDirection: 'row',
    gap: 32,
  },
  resultCol: {
    alignItems: 'center',
  },
  resultLabel: {
    color: theme.muted,
    fontSize: 12,
    marginBottom: 8,
  },
  resultName: {
    marginTop: 8,
    fontSize: 16,
    fontWeight: '700',
    color: theme.text,
  },
  resultButton: {
    marginTop: 16,
    width: '100%',
  },
});
