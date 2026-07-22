import React from 'react';
import { NavigationContainer, DefaultTheme } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { RootStackParamList } from './types';
import { HomeScreen } from '../screens/HomeScreen';
import { HowToPlayScreen } from '../screens/HowToPlayScreen';
import { ComputerMenuScreen } from '../screens/ComputerMenuScreen';
import { LocalGameScreen } from '../screens/LocalGameScreen';
import { YouGuessScreen } from '../screens/YouGuessScreen';
import { ComputerGuessesScreen } from '../screens/ComputerGuessesScreen';
import { theme } from '../theme';

const Stack = createNativeStackNavigator<RootStackParamList>();

const navTheme = {
  ...DefaultTheme,
  colors: {
    ...DefaultTheme.colors,
    background: theme.bg,
    card: theme.bg,
    text: theme.text,
    primary: theme.primary,
  },
};

export function RootNavigator() {
  return (
    <NavigationContainer theme={navTheme}>
      <Stack.Navigator
        screenOptions={{
          headerStyle: { backgroundColor: theme.bg },
          headerTintColor: theme.text,
          headerShadowVisible: false,
          headerTitleStyle: { color: theme.text },
        }}
      >
        <Stack.Screen name="Home" component={HomeScreen} options={{ headerShown: false }} />
        <Stack.Screen name="HowToPlay" component={HowToPlayScreen} options={{ title: 'Cómo jugar' }} />
        <Stack.Screen name="Local" component={LocalGameScreen} options={{ title: 'Mismo celular' }} />
        <Stack.Screen name="ComputerMenu" component={ComputerMenuScreen} options={{ title: 'Vs. la máquina' }} />
        <Stack.Screen name="YouGuess" component={YouGuessScreen} options={{ title: 'Tú adivinas' }} />
        <Stack.Screen name="ComputerGuesses" component={ComputerGuessesScreen} options={{ title: 'La máquina adivina' }} />
      </Stack.Navigator>
    </NavigationContainer>
  );
}
