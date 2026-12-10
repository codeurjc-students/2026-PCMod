import { create } from "zustand";

import type UserDTO from "~/dtos/UserDTO";
import { HttpError, logIn, logOut, reqIsLogged } from "~/services/users-service";

/**
 * State and actions exposed by {@link useUserStore}.
 *
 * @property {UserDTO | null} user Currently authenticated user profile, or `null` when logged out or loading.
 * @property {string | null} loginError Error message from authentication or user loading/refreshing actions, or `null`.
 * @property {number} lastImageChange Timestamp (`Date.now()`) used to cache-bust user profile images.
 * @property {() => void} updateLastImageChange Updates `lastImageChange` to the current timestamp.
 * @property {() => Promise<void>} loadLoggedUser Resets user/error state and loads the active session user via `reqIsLogged`, ignoring `HttpError` with status `401`.
 * @property {() => Promise<void>} refreshLoggedUser Reloads the active user profile via `reqIsLogged` without clearing current state beforehand.
 * @property {(username: string, password: string) => Promise<void>} loginUser Authenticates credentials via `logIn` and then calls `loadLoggedUser`.
 * @property {() => Promise<void>} logoutUser Clears `user` and `loginError` and calls `logOut`.
 */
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

/**
 * Zustand store managing authenticated user state, profile image cache timestamps,
 * and login, logout, load, and refresh flows.
 */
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
