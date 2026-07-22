import AsyncStorage from '@react-native-async-storage/async-storage';

const READ_KEY = 'amor-propio:read-capsulas';
const LAST_KEY = 'amor-propio:last-capsula';

export async function getReadCapsulas(): Promise<number[]> {
  const raw = await AsyncStorage.getItem(READ_KEY);
  return raw ? (JSON.parse(raw) as number[]) : [];
}

export async function markCapsulaRead(number: number): Promise<number[]> {
  const current = await getReadCapsulas();
  if (current.includes(number)) return current;
  const next = [...current, number];
  await AsyncStorage.setItem(READ_KEY, JSON.stringify(next));
  return next;
}

export async function getLastCapsula(): Promise<number | null> {
  const raw = await AsyncStorage.getItem(LAST_KEY);
  return raw ? Number(raw) : null;
}

export async function setLastCapsula(number: number): Promise<void> {
  await AsyncStorage.setItem(LAST_KEY, String(number));
}
