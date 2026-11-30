import {
  useCallback,
  useEffect,
  useState,
} from "react";
import apiClient, { getApiErrorMessage } from "../api/client";
import { useAuth } from "./authContextState";
import { InventoryContext } from "./inventoryContextState";

export const InventoryProvider = ({ children }) => {
  const { user, isLoading: isAuthLoading } = useAuth();
  const [inventory, setInventory] = useState([]);
  const [inventoryOwnerId, setInventoryOwnerId] = useState(null);
  const [isLoading, setIsLoading] = useState(false);
  const [errorState, setErrorState] = useState({ userId: null, message: "" });
  const isLoadingInventory =
    Boolean(user) && (isLoading || inventoryOwnerId !== user.id);
  const visibleInventory =
    user && inventoryOwnerId === user.id ? inventory : [];
  const error =
    user && errorState.userId === user.id ? errorState.message : "";

  const refreshInventory = useCallback(async () => {
    if (!user) {
      setInventory([]);
      return [];
    }

    setIsLoading(true);
    try {
      const { data } = await apiClient.get("/inventory");
      setInventory(data);
      setInventoryOwnerId(user.id);
      setErrorState({ userId: user.id, message: "" });
      return data;
    } catch (requestError) {
      setErrorState({
        userId: user.id,
        message: getApiErrorMessage(requestError, "Unable to load your inventory."),
      });
      throw requestError;
    } finally {
      setIsLoading(false);
    }
  }, [user]);

  useEffect(() => {
    let active = true;

    if (isAuthLoading || !user) {
      return () => {
        active = false;
      };
    }

    apiClient
      .get("/inventory")
      .then(({ data }) => {
        if (active) {
          setInventory(data);
          setInventoryOwnerId(user.id);
          setErrorState({ userId: user.id, message: "" });
        }
      })
      .catch((requestError) => {
        if (active) {
          setErrorState({
            userId: user.id,
            message: getApiErrorMessage(
              requestError,
              "Unable to load your inventory.",
            ),
          });
        }
      })
      .finally(() => {
        if (active) {
          setIsLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, [isAuthLoading, user]);

  const addToInventory = async (car) => {
    if (!user) {
      return { success: false, message: "Sign in to save cars to your inventory." };
    }

    try {
      const { data } = await apiClient.post(`/inventory/${car.id}`);
      setInventory((currentInventory) => {
        const currentUserInventory =
          inventoryOwnerId === user.id ? currentInventory : [];
        if (currentUserInventory.some((item) => item.id === data.id)) {
          return currentUserInventory;
        }
        return [...currentUserInventory, data];
      });
      setInventoryOwnerId(user.id);
      setErrorState({ userId: user.id, message: "" });
      return { success: true };
    } catch (requestError) {
      const message = getApiErrorMessage(
        requestError,
        "Unable to add this car to your inventory.",
      );
      setErrorState({ userId: user.id, message });
      return { success: false, message };
    }
  };

  const removeFromInventory = async (id) => {
    if (!user) {
      return { success: false, message: "Sign in to update your inventory." };
    }

    try {
      await apiClient.delete(`/inventory/${id}`);
      setInventory((currentInventory) =>
        inventoryOwnerId === user.id
          ? currentInventory.filter((car) => car.id !== id)
          : currentInventory,
      );
      setErrorState({ userId: user.id, message: "" });
      return { success: true };
    } catch (requestError) {
      const message = getApiErrorMessage(
        requestError,
        "Unable to remove this car from your inventory.",
      );
      setErrorState({ userId: user.id, message });
      return { success: false, message };
    }
  };

  const clearInventory = () => {
    setInventory([]);
    setInventoryOwnerId(user?.id ?? null);
  };

  return (
    <InventoryContext.Provider
      value={{
        inventory: visibleInventory,
        isLoading: isLoadingInventory,
        error,
        addToInventory,
        removeFromInventory,
        refreshInventory,
        clearInventory,
      }}
    >
      {children}
    </InventoryContext.Provider>
  );
};