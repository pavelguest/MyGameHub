import { memo } from 'react';
import { styles } from './GameScreen.styles';
import { View } from 'react-native';
import WebView from 'react-native-webview';
import { GameScreenProps } from './GameScren.types';

const GameScreen: React.FC<GameScreenProps> = ({ route }) => {
  const url = route.params.url || null;

  return (
    <View style={styles.container}>
      <WebView
        source={{ uri: url }}
        style={styles.webview}
        onMessage={event => {
          /* код сохранения на сервер */
        }}
      />
    </View>
  );
};
export default memo(GameScreen);
