import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { GameScreen } from 'src/screens/GameScreen';
import { HomeScreen } from 'src/screens/HomeScreen';
import { RootStackParamList } from 'src/types/navigation';

const RootStack = createNativeStackNavigator<RootStackParamList>({
  screens: {
    Home: {
      screen: HomeScreen,
      options: { title: 'Игры' },
    },
    Game: {
      screen: GameScreen,
      options: { title: 'Игры' },
    },
  },
});

export default RootStack;
