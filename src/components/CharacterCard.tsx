import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { Character } from '../game/types';
import { CharacterAvatar } from './CharacterAvatar';
import { theme } from '../theme';

interface Props {
  character: Character;
  eliminated?: boolean;
  selected?: boolean;
  onPress?: (character: Character) => void;
  disabled?: boolean;
}

export function CharacterCard({ character, eliminated, selected, onPress, disabled }: Props) {
  return (
    <Pressable
      style={({ pressed }) => [
        styles.card,
        selected && styles.selected,
        pressed && !disabled && styles.pressed,
      ]}
      onPress={() => onPress?.(character)}
      disabled={disabled}
    >
      <View style={eliminated && styles.dimmed}>
        <CharacterAvatar character={character} size={64} />
      </View>
      <Text numberOfLines={1} style={[styles.name, eliminated && styles.nameDimmed]}>
        {character.name}
      </Text>
      {eliminated && (
        <View style={styles.crossOverlay}>
          <View style={styles.crossLine1} />
          <View style={styles.crossLine2} />
        </View>
      )}
    </Pressable>
  );
}

const styles = StyleSheet.create({
  card: {
    width: 78,
    alignItems: 'center',
    paddingVertical: 8,
    paddingHorizontal: 4,
    borderRadius: 12,
    backgroundColor: theme.card,
    margin: 4,
  },
  pressed: {
    opacity: 0.7,
  },
  selected: {
    borderWidth: 3,
    borderColor: theme.primary,
  },
  dimmed: {
    opacity: 0.35,
  },
  name: {
    marginTop: 4,
    fontSize: 12,
    fontWeight: '600',
    color: theme.textDark,
  },
  nameDimmed: {
    color: '#999',
  },
  crossOverlay: {
    ...StyleSheet.absoluteFill,
    alignItems: 'center',
    justifyContent: 'center',
  },
  crossLine1: {
    position: 'absolute',
    width: '90%',
    height: 3,
    backgroundColor: theme.danger,
    transform: [{ rotate: '45deg' }],
  },
  crossLine2: {
    position: 'absolute',
    width: '90%',
    height: 3,
    backgroundColor: theme.danger,
    transform: [{ rotate: '-45deg' }],
  },
});
