import { Trait, TraitQuestion } from '../game/types';

export const ALL_TRAITS: Trait[] = [
  'glasses',
  'hat',
  'beard',
  'mustache',
  'earrings',
  'longHair',
  'bald',
  'hairDark',
  'hairLight',
  'hairRed',
  'freckles',
  'male',
];

export const TRAIT_QUESTIONS: TraitQuestion[] = [
  { trait: 'glasses', label: 'Lentes', question: '¿Tu personaje usa lentes?' },
  { trait: 'hat', label: 'Sombrero', question: '¿Tu personaje usa sombrero o gorra?' },
  { trait: 'beard', label: 'Barba', question: '¿Tu personaje tiene barba?' },
  { trait: 'mustache', label: 'Bigote', question: '¿Tu personaje tiene bigote?' },
  { trait: 'earrings', label: 'Aretes', question: '¿Tu personaje usa aretes?' },
  { trait: 'longHair', label: 'Pelo largo', question: '¿Tu personaje tiene el pelo largo?' },
  { trait: 'bald', label: 'Calvo', question: '¿Tu personaje es calvo?' },
  { trait: 'hairDark', label: 'Pelo oscuro', question: '¿Tu personaje tiene el pelo oscuro/negro?' },
  { trait: 'hairLight', label: 'Pelo claro', question: '¿Tu personaje tiene el pelo rubio/claro?' },
  { trait: 'hairRed', label: 'Pelo rojo', question: '¿Tu personaje es pelirrojo?' },
  { trait: 'freckles', label: 'Pecas', question: '¿Tu personaje tiene pecas?' },
  { trait: 'male', label: 'Hombre', question: '¿Tu personaje es hombre?' },
];
