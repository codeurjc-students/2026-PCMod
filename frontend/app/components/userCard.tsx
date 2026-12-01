import type UserDTO from "~/dtos/UserDTO";
import { Image } from "react-bootstrap";

export default function UserCard({ user }: Readonly<{ user: UserDTO }>) {
  return (
    <div className="user-card">
      <div className="user-image">
        <Image
          src={`/api/v1/users/${user.id}/image`}
          width="65"
          height="65"
          alt="userImage"
          className="rounded-circle"
        />
      </div>
      <div className="user-information">
        <h3 id={`user-${user.id}-title`}>Usuario #{user.id}: {user.name} {user.surname}</h3>
        <h4 id={`user-${user.id}-username-email`}>{user.username} | {user.email}</h4>
        <h4 id={`user-${user.id}-address`}>{user.address}</h4>
      </div>
    </div>
  );
}