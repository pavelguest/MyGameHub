import { memo } from 'react';
import { Pressable, Text, View } from 'react-native';
import { styles } from './HomeScreen.styles';
import { HomeScreenProps } from './HomeScreen.types';
import { useNavigation } from 'src/navigation/navigation';

const GAMES = [
  { title: 'Поймай зайцев', url: 'https://pavelguest.github.io/snake/' },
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
