import React, { useState } from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { RootStackParamList } from '../navigation/types';
import { CHARACTERS } from '../data/characters';
import { Character } from '../game/types';
import { CharacterGrid } from '../components/CharacterGrid';
import { PrimaryButton } from '../components/PrimaryButton';
import { PassDeviceScreen } from '../components/PassDeviceScreen';
import { ConfirmModal } from '../components/ConfirmModal';
import { CharacterAvatar } from '../components/CharacterAvatar';
import { theme } from '../theme';

type Props = NativeStackScreenProps<RootStackParamList, 'Local'>;

type Phase = 'secret1' | 'pass1' | 'secret2' | 'pass2' | 'play' | 'passTurn' | 'result';

export function LocalGameScreen({ navigation }: Props) {
  const [phase, setPhase] = useState<Phase>('secret1');
  const [player1Secret, setPlayer1Secret] = useState<Character | null>(null);
  const [player2Secret, setPlayer2Secret] = useState<Character | null>(null);
  const [currentTurn, setCurrentTurn] = useState<1 | 2>(1);
  const [eliminated1, setEliminated1] = useState<Set<string>>(new Set());
  const [eliminated2, setEliminated2] = useState<Set<string>>(new Set());
  const [guessMode, setGuessMode] = useState(false);
  const [pendingGuess, setPendingGuess] = useState<Character | null>(null);
  const [winner, setWinner] = useState<1 | 2 | null>(null);

  function resetGame() {
    setPlayer1Secret(null);
    setPlayer2Secret(null);
    setCurrentTurn(1);
    setEliminated1(new Set());
    setEliminated2(new Set());
    setGuessMode(false);
    setPendingGuess(null);
    setWinner(null);
    setPhase('secret1');
  }

  const currentEliminated = currentTurn === 1 ? eliminated1 : eliminated2;
  const setCurrentEliminated = currentTurn === 1 ? setEliminated1 : setEliminated2;
  const opponentSecret = currentTurn === 1 ? player2Secret : player1Secret;

  function toggleEliminate(character: Character) {
    setCurrentEliminated((prev) => {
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
    if (!pendingGuess || !opponentSecret) return;
    setGuessMode(false);
    if (pendingGuess.id === opponentSecret.id) {
      setWinner(currentTurn);
      setPhase('result');
    } else {
      setWinner(currentTurn === 1 ? 2 : 1);
      setPhase('result');
    }
    setPendingGuess(null);
  }

  function endTurn() {
    setGuessMode(false);
    setPhase('passTurn');
  }

  if (phase === 'secret1' || phase === 'secret2') {
    const playerNumber = phase === 'secret1' ? 1 : 2;
    return (
      <SafeAreaView style={styles.container}>
        <Text style={styles.header}>Jugador {playerNumber}: elige tu personaje secreto</Text>
        <Text style={styles.subheader}>No dejes que el otro jugador lo vea</Text>
        <CharacterGrid
          characters={CHARACTERS}
          onPressCharacter={(character) => {
            if (playerNumber === 1) {
              setPlayer1Secret(character);
              setPhase('pass1');
            } else {
              setPlayer2Secret(character);
              setPhase('pass2');
            }
          }}
        />
      </SafeAreaView>
    );
  }

  if (phase === 'pass1') {
    return (
      <SafeAreaView style={styles.container}>
        <PassDeviceScreen
          title="Pasa el celular"
          message="Ahora le toca al Jugador 2 elegir su personaje secreto."
          buttonLabel="Soy el Jugador 2"
          onContinue={() => setPhase('secret2')}
        />
      </SafeAreaView>
    );
  }

  if (phase === 'pass2') {
    return (
      <SafeAreaView style={styles.container}>
        <PassDeviceScreen
          title="¡Listo!"
          message="Pasa el celular de vuelta. Empieza el Jugador 1 preguntando."
          buttonLabel="Empezar a jugar"
          onContinue={() => setPhase('play')}
        />
      </SafeAreaView>
    );
  }

  if (phase === 'passTurn') {
    const next = currentTurn === 1 ? 2 : 1;
    return (
      <SafeAreaView style={styles.container}>
        <PassDeviceScreen
          title="Pasa el celular"
          message={`Turno del Jugador ${next}.`}
          buttonLabel={`Soy el Jugador ${next}`}
          onContinue={() => {
            setCurrentTurn(next);
            setPhase('play');
          }}
        />
      </SafeAreaView>
    );
  }

  if (phase === 'result' && winner && player1Secret && player2Secret) {
    const loserSecret = winner === 1 ? player2Secret : player1Secret;
    return (
      <SafeAreaView style={styles.container}>
        <View style={styles.resultContainer}>
          <Text style={styles.resultTitle}>¡Jugador {winner} ganó! 🎉</Text>
          <Text style={styles.resultSubtitle}>El personaje era</Text>
          <CharacterAvatar character={loserSecret} size={100} />
          <Text style={styles.resultName}>{loserSecret.name}</Text>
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
      <Text style={styles.header}>Turno del Jugador {currentTurn}</Text>
      <Text style={styles.subheader}>
        {guessMode ? 'Toca al personaje que crees que es' : 'Pregunta y toca para descartar personajes'}
      </Text>
      <CharacterGrid characters={CHARACTERS} eliminatedIds={currentEliminated} onPressCharacter={handleCardPress} />
      <View style={styles.actions}>
        <PrimaryButton
          label={guessMode ? 'Cancelar' : 'Voy a adivinar'}
          variant={guessMode ? 'outline' : 'secondary'}
          onPress={() => setGuessMode((v) => !v)}
          style={styles.actionButton}
        />
        <PrimaryButton label="Terminar turno" onPress={endTurn} style={styles.actionButton} />
      </View>

      <ConfirmModal
        visible={!!pendingGuess}
        title={`¿Es ${pendingGuess?.name}?`}
        message="Si te equivocas, pierdes la partida."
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
    fontSize: 20,
    fontWeight: '800',
    color: theme.text,
    textAlign: 'center',
    marginTop: 12,
  },
  subheader: {
    fontSize: 14,
    color: theme.muted,
    textAlign: 'center',
    marginTop: 4,
    marginBottom: 12,
  },
  actions: {
    flexDirection: 'row',
    paddingHorizontal: 16,
    paddingBottom: 16,
    gap: 12,
  },
  actionButton: {
    flex: 1,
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
