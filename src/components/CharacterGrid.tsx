import React from 'react';
import { FlatList, StyleSheet } from 'react-native';
import { Character } from '../game/types';
import { CharacterCard } from './CharacterCard';

interface Props {
  characters: Character[];
  eliminatedIds?: Set<string>;
  selectedId?: string | null;
  onPressCharacter?: (character: Character) => void;
}

export function CharacterGrid({ characters, eliminatedIds, selectedId, onPressCharacter }: Props) {
  return (
    <FlatList
      data={characters}
      keyExtractor={(item) => item.id}
      numColumns={4}
      contentContainerStyle={styles.content}
      columnWrapperStyle={styles.row}
      renderItem={({ item }) => (
        <CharacterCard
          character={item}
          eliminated={eliminatedIds?.has(item.id)}
          selected={selectedId === item.id}
          onPress={onPressCharacter}
        />
      )}
    />
  );
}

const styles = StyleSheet.create({
  content: {
    paddingHorizontal: 8,
    paddingBottom: 24,
  },
  row: {
    justifyContent: 'center',
  },
});
