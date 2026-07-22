import raw from './capsulas.json';
import type { Capsula } from './types';

export const capsulas = raw as Capsula[];

export function getCapsula(number: number): Capsula | undefined {
  return capsulas.find((c) => c.number === number);
}

export const TOTAL_CAPSULAS = capsulas.length;
