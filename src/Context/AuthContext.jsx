import { useEffect, useState } from "react";
import apiClient, { getApiErrorMessage } from "../api/client";
import { AuthContext } from "./authContextState";

const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [authError, setAuthError] = useState("");

  useEffect(() => {
    let active = true;
    apiClient
      .get("/auth/me")
      .then(({ data }) => {
        if (active) {
          setUser(data);
          setAuthError("");
        }
      })
      .catch((error) => {
        if (active) {
          setUser(null);
          setAuthError(
            error.response?.status === 401
              ? ""
              : getApiErrorMessage(error, "Unable to verify your session."),
          );
        }
      })
      .finally(() => {
        if (active) setIsLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    const handleUnauthorized = () => {
      setUser(null);
      setAuthError("Your session has expired. Please sign in again.");
    };

    window.addEventListener("autokart:unauthorized", handleUnauthorized);
    return () =>
      window.removeEventListener("autokart:unauthorized", handleUnauthorized);
  }, []);

  const registerUser = async (userData) => {
    try {
      const { data } = await apiClient.post("/auth/register", userData);
      setAuthError("");
      return { success: true, user: data, message: "Registration successful" };
    } catch (error) {
      return {
        success: false,
        message: getApiErrorMessage(error, "Unable to create your account."),
      };
    }
  };

  const login = async (email, password) => {
    try {
      const { data } = await apiClient.post("/auth/login", { email, password });
      setUser(data);
      setAuthError("");
      return { success: true, user: data };
    } catch (error) {
      return {
        success: false,
        message: getApiErrorMessage(error, "Unable to sign in."),
      };
    }
  };

  const updateCurrentUser = async (profile) => {
    const { data } = await apiClient.put("/users/me", profile);
    setUser(data);
    return data;
  };

  const logout = async () => {
    try {
      await apiClient.post("/auth/logout");
      setAuthError("");
      return { success: true };
    } catch (error) {
      const message = getApiErrorMessage(error, "Unable to end your session.");
      setAuthError(message);
      return { success: false, message };
    } finally {
      setUser(null);
    }
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        isLoading,
        authError,
        registerUser,
        login,
        logout,
        updateCurrentUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export default AuthProvider;