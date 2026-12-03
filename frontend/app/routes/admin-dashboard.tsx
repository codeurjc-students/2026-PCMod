import { useEffect, useState } from "react";
import type { Route } from "./+types/admin-dashboard";
import { Cart, Person, Plus } from "react-bootstrap-icons";
import OrderCard from "~/components/orderCard";
import UserCard from "~/components/userCard";
import { Button } from "react-bootstrap";
import { getUsers } from "~/services/users-service";
import { getOrders } from "~/services/orders-service";

export async function clientLoader({ request }: Route.ClientLoaderArgs) {

  const url = new URL(request.url);
  const usersPage = Number(url.searchParams.get("usersPage") ?? 0);
  const usersResult = await getUsers(usersPage);
  const purchasesPage = Number(url.searchParams.get("purchasesPage") ?? 0);
  const purchasesResult = await getOrders(purchasesPage);

  return { userItems: usersResult.items, userHasNext: usersResult.hasNext, purchaseItems: purchasesResult.items, purchaseHasNext: purchasesResult.hasNext };
}

export default function AdminDashboard({ loaderData }: Route.ComponentProps) {
  const [users, setUsers] = useState(loaderData.userItems);
  const [userHasNext, setUserHasNext] = useState(loaderData.userHasNext);
  const [purchases, setPurchases] = useState(loaderData.purchaseItems);
  const [purchaseHasNext, setPurchaseHasNext] = useState(loaderData.purchaseHasNext);
  const [currentUsersPage, setCurrentUsersPage] = useState(1);
  const [currentPurchasesPage, setCurrentPurchasesPage] = useState(1);
  const [isLoadingMoreUsers, setIsLoadingMoreUsers] = useState(false);
  const [isLoadingMorePurchases, setIsLoadingMorePurchases] = useState(false);
  const [loadMoreUsersError, setLoadMoreUsersError] = useState(false);
  const [loadMorePurchasesError, setLoadMorePurchasesError] = useState(false);

  useEffect(() => {
    setUsers(loaderData.userItems);
    setUserHasNext(loaderData.userHasNext);
    setCurrentUsersPage(1);
    setIsLoadingMoreUsers(false);
    setLoadMoreUsersError(false);
    setPurchases(loaderData.purchaseItems);
    setPurchaseHasNext(loaderData.purchaseHasNext);
    setCurrentPurchasesPage(1);
    setIsLoadingMorePurchases(false);
    setLoadMorePurchasesError(false);
  }, [loaderData]);

  const handleLoadMoreUsers = async () => {
    if (isLoadingMoreUsers || !userHasNext) {
      return;
    }

    setIsLoadingMoreUsers(true);
    setLoadMoreUsersError(false);

    try {
      const result = await getUsers(currentUsersPage);
      setUsers((previousUsers) => [...previousUsers, ...result.items]);
      setUserHasNext(result.hasNext);

      if (result.hasNext) {
        setCurrentUsersPage((previousPage) => previousPage + 1);
      }
    } catch {
      setLoadMoreUsersError(true);
    } finally {
      setIsLoadingMoreUsers(false);
    }
  };

  const handleLoadMorePurchases = async () => {
    if (isLoadingMorePurchases || !purchaseHasNext) {
      return;
    }

    setIsLoadingMorePurchases(true);
    setLoadMorePurchasesError(false);

    try {
      const result = await getOrders(currentPurchasesPage);
      setPurchases((previousPurchases) => [...previousPurchases, ...result.items]);
      setPurchaseHasNext(result.hasNext);

      if (result.hasNext) {
        setCurrentPurchasesPage((previousPage) => previousPage + 1);
      }
    } catch {
      setLoadMorePurchasesError(true);
    } finally {
      setIsLoadingMorePurchases(false);
    }
  };

  return (
    <main className="main">
      <div className="container">
        <div className="purchases-header">
          <Cart />
          <h2 id="purchases-title" className="purchases-title">Listado de compras:</h2>
        </div>
        <div className="purchases-list">
          {purchases.length === 0 ? (
            <p id="no-purchases" className="no-purchases">No hay compras registradas.</p>
          ) : (
            <>
            <div className="purchases-cards">
              {purchases.map((purchase) => (
                <OrderCard key={purchase.id} order={purchase} />
              ))}
            </div>
            <div className="load-more-purchases-container">              
              {loadMorePurchasesError && (
                <p id="load-more-purchases-error" className="text-danger" role="alert">
                  Hubo un problema al cargar más compras. Por favor, pruebe de nuevo.
                </p>
              )}
              {purchases.length > 0 && purchaseHasNext && (
                <Button onClick={handleLoadMorePurchases} disabled={isLoadingMorePurchases} type="button" name="loadMorePurchases" className="pcmod-button">
                  <Plus />
                  {!isLoadingMorePurchases && (
                    " Cargar más compras"
                  )}
                </Button>
              )}
            </div>
            </>
          )}
        </div>
        <div className="users-header">
          <Person />
          <h2 id="users-title" className="users-title">Listado de usuarios:</h2>
        </div>
        <div className="users-list">
          {users.length === 0 ? (
            <p id="no-users" className="no-users">No hay usuarios registrados.</p>
          ) : (
            <>
            <div className="users-cards">
              {users.map((user) => (
                <UserCard key={user.id} user={user} />
              ))}
            </div>
            <div className="load-more-users-container">
              {loadMoreUsersError && (
                <p id="load-more-users-error" className="text-danger" role="alert">
                  Hubo un problema al cargar más usuarios. Por favor, pruebe de nuevo.
                </p>
              )}
              {users.length > 0 && userHasNext && (
                <Button onClick={handleLoadMoreUsers} disabled={isLoadingMoreUsers} type="button" name="loadMoreUsers" className="pcmod-button">
                  <Plus />
                  {!isLoadingMoreUsers && (
                    " Cargar más usuarios"
                  )}
                </Button>
              )}
            </div>
            </>
          )}
        </div>
      </div>
    </main>
  );
}