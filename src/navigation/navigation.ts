import { AppNavigationProp } from '../types/navigation';
import { useNavigation as useNavigationRN } from '@react-navigation/native';

export const useNavigation = () => useNavigationRN<AppNavigationProp>();
