import { Character, Trait } from './types';

export function filterByAnswer(candidates: Character[], trait: Trait, answer: boolean): Character[] {
  return candidates.filter((c) => c.traits[trait] === answer);
}

/**
 * Elige el rasgo que divide a los candidatos de forma más pareja
 * (máxima ganancia de información), ignorando rasgos ya preguntados
 * o que no aportan nada (todos sí o todos no).
 */
export function bestTrait(candidates: Character[], askedTraits: Set<Trait>, allTraits: Trait[]): Trait | null {
  let best: Trait | null = null;
  let bestScore = Infinity;

  for (const trait of allTraits) {
    if (askedTraits.has(trait)) continue;
    const yesCount = candidates.filter((c) => c.traits[trait]).length;
    const noCount = candidates.length - yesCount;
    if (yesCount === 0 || noCount === 0) continue;

    const score = Math.abs(yesCount - noCount);
    if (score < bestScore) {
      bestScore = score;
      best = trait;
    }
  }

  return best;
}

export function pickRandom<T>(items: T[]): T {
  return items[Math.floor(Math.random() * items.length)];
}
