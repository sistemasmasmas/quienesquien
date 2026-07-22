import { Character, Trait } from '../game/types';

type HairColor = 'dark' | 'light' | 'red' | 'bald';

interface RawCharacter {
  id: string;
  name: string;
  color: string;
  male: boolean;
  glasses?: boolean;
  hat?: boolean;
  beard?: boolean;
  mustache?: boolean;
  earrings?: boolean;
  longHair?: boolean;
  hair: HairColor;
  freckles?: boolean;
}

const PALETTE = [
  '#F6A5A5', '#A5C9F6', '#A5F6C9', '#F6E2A5', '#C9A5F6',
  '#F6A5D6', '#A5F6E2', '#F6C9A5', '#B5F6A5', '#A5B5F6',
  '#F6A5A5', '#D6F6A5',
];

function build(raw: RawCharacter): Character {
  const traits: Record<Trait, boolean> = {
    glasses: !!raw.glasses,
    hat: !!raw.hat,
    beard: !!raw.beard,
    mustache: !!raw.mustache,
    earrings: !!raw.earrings,
    longHair: !!raw.longHair,
    bald: raw.hair === 'bald',
    hairDark: raw.hair === 'dark',
    hairLight: raw.hair === 'light',
    hairRed: raw.hair === 'red',
    freckles: !!raw.freckles,
    male: raw.male,
  };
  return { id: raw.id, name: raw.name, color: raw.color, traits };
}

const RAW: RawCharacter[] = [
  { id: '1', name: 'Mateo', color: PALETTE[0], male: true, glasses: true, hair: 'dark' },
  { id: '2', name: 'Sofía', color: PALETTE[1], male: false, earrings: true, longHair: true, hair: 'light' },
  { id: '3', name: 'Lucas', color: PALETTE[2], male: true, hat: true, beard: true, mustache: true, hair: 'dark' },
  { id: '4', name: 'Valentina', color: PALETTE[3], male: false, earrings: true, longHair: true, hair: 'red', freckles: true },
  { id: '5', name: 'Diego', color: PALETTE[4], male: true, mustache: true, hair: 'bald' },
  { id: '6', name: 'Camila', color: PALETTE[5], male: false, glasses: true, hair: 'dark' },
  { id: '7', name: 'Santiago', color: PALETTE[6], male: true, hat: true, hair: 'light' },
  { id: '8', name: 'Isabella', color: PALETTE[7], male: false, earrings: true, longHair: true, hair: 'dark' },
  { id: '9', name: 'Emiliano', color: PALETTE[8], male: true, glasses: true, beard: true, mustache: true, longHair: true, hair: 'dark' },
  { id: '10', name: 'Renata', color: PALETTE[9], male: false, glasses: true, hair: 'light', freckles: true },
  { id: '11', name: 'Joaquín', color: PALETTE[10], male: true, hair: 'bald' },
  { id: '12', name: 'Martina', color: PALETTE[11], male: false, hat: true, earrings: true, longHair: true, hair: 'dark' },
  { id: '13', name: 'Nicolás', color: PALETTE[0], male: true, beard: true, hair: 'light' },
  { id: '14', name: 'Antonella', color: PALETTE[1], male: false, earrings: true, longHair: true, hair: 'red' },
  { id: '15', name: 'Benjamín', color: PALETTE[2], male: true, glasses: true, hair: 'dark', freckles: true },
  { id: '16', name: 'Julieta', color: PALETTE[3], male: false, glasses: true, longHair: true, hair: 'light' },
  { id: '17', name: 'Tomás', color: PALETTE[4], male: true, hat: true, beard: true, longHair: true, hair: 'dark' },
  { id: '18', name: 'Regina', color: PALETTE[5], male: false, hat: true, earrings: true, hair: 'light' },
  { id: '19', name: 'Samuel', color: PALETTE[6], male: true, mustache: true, hair: 'red', freckles: true },
  { id: '20', name: 'Paula', color: PALETTE[7], male: false, glasses: true, earrings: true, longHair: true, hair: 'dark' },
  { id: '21', name: 'Gael', color: PALETTE[8], male: true, hair: 'bald' },
  { id: '22', name: 'Daniela', color: PALETTE[9], male: false, longHair: true, hair: 'light', freckles: true },
  { id: '23', name: 'Álvaro', color: PALETTE[10], male: true, glasses: true, hat: true, beard: true, mustache: true, hair: 'dark' },
  { id: '24', name: 'Ximena', color: PALETTE[11], male: false, earrings: true, longHair: true, hair: 'red' },
];

export const CHARACTERS: Character[] = RAW.map(build);
