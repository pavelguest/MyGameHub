import { NativeStackNavigationProp } from '@react-navigation/native-stack';

export type RootStackParamList = {
  Home: undefined;
  Game: {
    url: string;
  };
};

export type AppNavigationProp = NativeStackNavigationProp<RootStackParamList>;
