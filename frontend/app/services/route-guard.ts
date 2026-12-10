import type UserDTO from "~/dtos/UserDTO";
import { HttpError, reqIsLogged } from "~/services/users-service";

/**
 * Verifies that there is an authenticated user with the `"ADMIN"` role and returns their profile.
 *
 * @returns Promise resolving to the {@link UserDTO} of the authenticated admin user.
 * @throws {@link HttpError} with status `401` if no user is logged in, or status `403` if the user lacks the `"ADMIN"` role.
 */
export async function requireAdminUser(): Promise<UserDTO> {

    const user = await reqIsLogged();

    if (!user) {
      throw new HttpError(401, "Unauthorized");
    }

    const isAdmin = user.roles?.includes("ADMIN");

    if (!isAdmin) {
      throw new HttpError(403, "Forbidden");
    }

    return user;
}
