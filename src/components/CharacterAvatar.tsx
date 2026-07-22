import React from 'react';
import { Image, StyleSheet, Text, View } from 'react-native';
import { Character } from '../game/types';
import { characterImages } from '../data/characterImages';

function getInitials(name: string): string {
  return name
    .split(' ')
    .map((part) => part[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();
}

interface Props {
  character: Character;
  size?: number;
}

export function CharacterAvatar({ character, size = 72 }: Props) {
  const source = characterImages[character.id];
  const style = { width: size, height: size, borderRadius: size / 2 };

  if (source) {
    return <Image source={source} style={[styles.image, style]} />;
  }

  return (
    <View style={[styles.placeholder, style, { backgroundColor: character.color }]}>
      <Text style={[styles.initials, { fontSize: size / 2.6 }]}>{getInitials(character.name)}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  image: {
    backgroundColor: '#ddd',
  },
  placeholder: {
    alignItems: 'center',
    justifyContent: 'center',
  },
  initials: {
    fontWeight: '700',
    color: '#1B1035',
  },
});
