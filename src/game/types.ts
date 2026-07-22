export type Trait =
  | 'glasses'
  | 'hat'
  | 'beard'
  | 'mustache'
  | 'earrings'
  | 'longHair'
  | 'bald'
  | 'hairDark'
  | 'hairLight'
  | 'hairRed'
  | 'freckles'
  | 'male';

export interface Character {
  id: string;
  name: string;
  color: string;
  traits: Record<Trait, boolean>;
}

export interface TraitQuestion {
  trait: Trait;
  label: string;
  question: string;
}
