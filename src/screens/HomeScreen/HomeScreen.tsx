import { memo } from 'react';
import { Pressable, Text, View } from 'react-native';
import { styles } from './HomeScreen.styles';
import { HomeScreenProps } from './HomeScreen.types';
import { useNavigation } from 'src/navigation/navigation';

const GAMES = [
  { title: 'Поймай зайца', url: 'https://pavelguest.github.io/snake/' },
  { title: '3 в ряд', url: 'https://pavelguest.github.io/match-3-game/' },
  { title: 'Найди пару', url: 'https://pavelguest.github.io/memory/' },
  // { title: 'Тест', url: 'http://192.168.0.196:5173/' },
];

const HomeScreen: React.FC<HomeScreenProps> = () => {
  const navigation = useNavigation();

  return (
    <View style={styles.container}>
      {GAMES.map(game => {
        return (
          <Pressable
            key={game.title}
            style={styles.button}
            onPress={() =>
              navigation.navigate('Game', {
                url: game.url,
              })
            }
          >
            <Text style={styles.buttonText}>{game.title}</Text>
          </Pressable>
        );
      })}
    </View>
  );
};

export default memo(HomeScreen);
