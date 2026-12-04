import { create } from "zustand";

import type UserDTO from "~/dtos/UserDTO";
import { HttpError, logIn, logOut, reqIsLogged } from "~/services/users-service";

interface UserState {
  user: UserDTO | null;
  loginError: string | null;
  lastImageChange: number;
  updateLastImageChange: () => void;
  loadLoggedUser: () => Promise<void>;
  refreshLoggedUser: () => Promise<void>;
  loginUser: (username: string, password: string) => Promise<void>;
  logoutUser: () => Promise<void>;
}

export const useUserStore = create<UserState>((set, get) => ({

  user: null,
  loginError: null,
  lastImageChange: Date.now(),

  updateLastImageChange: () => {
    set({ lastImageChange: Date.now() });
  },

  loadLoggedUser: async () => {

    set({ user: null, loginError: null });

    try {

      const user = await reqIsLogged();
      set({ user });

    } catch (error) {

      if (error instanceof HttpError && error.status === 401) {
        set({ user: null, loginError: null });
        return;
      }

      console.log(error);
      set({ loginError: "Error al cargar el usuario" });
    }

  },

  refreshLoggedUser: async () => {
    try {

      const user = await reqIsLogged();
      set({ user });

    } catch (error) {

      console.log(error);
      set({ loginError: "Error al actualizar el usuario" });
      
    }
  },

  loginUser: async (username: string, password: string) => {

    set({ user: null, loginError: null });

    try {

      await logIn(username, password);
      await get().loadLoggedUser();

    } catch (error) {

      console.log(error);
      const message = "Error al iniciar sesión. Por favor, inténtelo de nuevo";
      set({ loginError: message });

    }

  },

  logoutUser: async () => {

    set({ user: null, loginError: null });

    try {

      await logOut();

    } catch (error) {

      console.log(error);
      set({ loginError: "Error al cerrar sesión. Por favor, inténtenlo de nuevo" });

    }

  },

}));
