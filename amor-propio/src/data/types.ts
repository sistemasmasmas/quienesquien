export type CapsulaBlock =
  | { type: 'p'; text: string }
  | { type: 'heading'; text: string };

export interface Capsula {
  number: number;
  title: string;
  blocks: CapsulaBlock[];
}
