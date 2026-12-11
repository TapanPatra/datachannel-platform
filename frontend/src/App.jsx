
import React, { useEffect, useState } from "react";

import {
  getUsers,
  createUser,
  getChannels,
  addChannel,
  assignPublisher,
  assignSubscriber,
  publishData,
  getPublications,
  downloadPublication
} from "./api";

function App() {
  const [activePage, setActivePage] = useState("Dashboard");

  const [users, setUsers] = useState([]);
  const [channels, setChannels] = useState([]);
  const [publications, setPublications] = useState([]);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  // Form states
  const [userName, setUserName] = useState("");
  const [userRole, setUserRole] = useState("PUBLISHER");

  const [adminUserId, setAdminUserId] = useState("");
  const [channelName, setChannelName] = useState("");

  const [permissionChannelId, setPermissionChannelId] = useState("");
  const [permissionUserId, setPermissionUserId] = useState("");

  const [publishChannelId, setPublishChannelId] = useState("");
  const [publisherId, setPublisherId] = useState("");
  const [publishDataText, setPublishDataText] = useState("");
  const [metadataText, setMetadataText] = useState(
    '{"source":"React Frontend","type":"text"}'
  );

  const [selectedChannelId, setSelectedChannelId] = useState("");

  // Load initial data
  useEffect(() => {
    loadUsers();
    loadChannels();
  }, []);

  // Load publications when channel changes
  useEffect(() => {
    if (selectedChannelId) {
      loadPublications(selectedChannelId);
    } else {
      setPublications([]);
    }
  }, [selectedChannelId]);

  const clearMessages = () => {
    setError("");
    setMessage("");
  };

  const handleError = (err) => {
    console.error(err);

    const responseMessage =
      err.response?.data?.message ||
      err.response?.data?.error ||
      err.message ||
      "Something went wrong";

    setError(responseMessage);
    setMessage("");
  };

  // USERS
  const loadUsers = async () => {
    try {
      const response = await getUsers();
      setUsers(Array.isArray(response.data) ? response.data : response.data.content || []);
    } catch (err) {
      handleError(err);
    }
  };

  const handleCreateUser = async (e) => {
    e.preventDefault();
    clearMessages();

    try {
      await createUser({
        name: userName,
        role: userRole
      });

      setMessage("User created successfully.");
      setUserName("");
      await loadUsers();
    } catch (err) {
      handleError(err);
    }
  };

  // CHANNELS
  const loadChannels = async () => {
    try {
      const response = await getChannels();
      const data = Array.isArray(response.data)
        ? response.data
        : response.data.content || [];

      setChannels(data);

      if (data.length > 0 && !selectedChannelId) {
        setSelectedChannelId(data[0].channelId);
      }
    } catch (err) {
      handleError(err);
    }
  };

  const handleCreateChannel = async (e) => {
    e.preventDefault();
    clearMessages();

    try {
      await addChannel({
        adminUserId,
        channelName
      });

      setMessage("Channel created successfully.");
      setChannelName("");
      await loadChannels();
    } catch (err) {
      handleError(err);
    }
  };

  // PERMISSIONS
  const handleAssignPermission = async (e, type) => {
    e.preventDefault();
    clearMessages();

    try {
      const data = {
        adminUserId,
        userId: permissionUserId
      };

      if (type === "publisher") {
        await assignPublisher(permissionChannelId, data);
      } else {
        await assignSubscriber(permissionChannelId, data);
      }

      setMessage(
        `${type === "publisher" ? "Publisher" : "Subscriber"} permission assigned successfully.`
      );

      setPermissionUserId("");
    } catch (err) {
      handleError(err);
    }
  };

  // PUBLICATIONS
  const loadPublications = async (channelId) => {
    setLoading(true);
    clearMessages();

    try {
      const response = await getPublications(channelId, {
        page: 0,
        size: 20,
        sort: "publishedAt,desc"
      });

      const data = Array.isArray(response.data)
        ? response.data
        : response.data.content || [];

      setPublications(data);
    } catch (err) {
      handleError(err);
      setPublications([]);
    } finally {
      setLoading(false);
    }
  };

  const handlePublish = async (e) => {
    e.preventDefault();
    clearMessages();

    try {
      const metadata = JSON.parse(metadataText);

      await publishData(publishChannelId, {
        publisherId,
        metadata,
        data: publishDataText
      });

      setMessage("Data published successfully.");

      setPublishDataText("");

      if (selectedChannelId === publishChannelId) {
        await loadPublications(publishChannelId);
      }
    } catch (err) {
      if (err instanceof SyntaxError) {
        setError("Invalid metadata JSON. Please enter valid JSON.");
      } else {
        handleError(err);
      }
    }
  };

  const handleDownload = async (publicationId) => {
    clearMessages();

    try {
      const response = await downloadPublication(publicationId);

      const publication = response.data;

      alert(
        "Publication Data:\n\n" +
        JSON.stringify(publication, null, 2)
      );
    } catch (err) {
      handleError(err);
    }
  };

  const dashboardCards = [
    { title: "Total Users", value: users.length },
    { title: "Total Channels", value: channels.length },
    { title: "Total Publications", value: publications.length }
  ];

  return (
    <div className="app">

      <aside className="sidebar">
        <h2>DataChannel</h2>
        <p>Platform Management</p>

        {[
          "Dashboard",
          "Users",
          "Channels",
          "Permissions",
          "Publications"
        ].map((page) => (
          <button
            key={page}
            className={activePage === page ? "active" : ""}
            onClick={() => {
              setActivePage(page);
              clearMessages();
            }}
          >
            {page}
          </button>
        ))}
      </aside>

      <main className="main-content">

        <header>
          <h1>{activePage}</h1>
          <span>DataChannel Platform</span>
        </header>

        {error && (
          <div className="error-message">
            {error}
          </div>
        )}

        {message && (
          <div className="success-message">
            {message}
          </div>
        )}

        {/* DASHBOARD */}
        {activePage === "Dashboard" && (
          <section>
            <h2>Platform Overview</h2>

            <div className="dashboard-cards">
              {dashboardCards.map((card) => (
                <div className="dashboard-card" key={card.title}>
                  <h3>{card.title}</h3>
                  <h1>{card.value}</h1>
                </div>
              ))}
            </div>

            <button onClick={() => {
              loadUsers();
              loadChannels();

              if (selectedChannelId) {
                loadPublications(selectedChannelId);
              }
            }}>
              Refresh Dashboard
            </button>
          </section>
        )}

        {/* USERS */}
        {activePage === "Users" && (
          <section>
            <h2>Create User</h2>

            <form onSubmit={handleCreateUser}>
              <input
                placeholder="User Name"
                value={userName}
                onChange={(e) => setUserName(e.target.value)}
                required
              />

              <select
                value={userRole}
                onChange={(e) => setUserRole(e.target.value)}
              >
                <option value="ADMIN">ADMIN</option>
                <option value="PUBLISHER">PUBLISHER</option>
                <option value="SUBSCRIBER">SUBSCRIBER</option>
              </select>

              <button type="submit">Create User</button>
            </form>

            <h2>Users List</h2>

            <button onClick={loadUsers}>Refresh Users</button>

            <table>
              <thead>
                <tr>
                  <th>User ID</th>
                  <th>Name</th>
                  <th>Roles</th>
                </tr>
              </thead>

              <tbody>
                {users.map((user) => (
                  <tr key={user.userId}>
                    <td>{user.userId}</td>
                    <td>{user.name}</td>
                    <td>
                      {Array.isArray(user.roles)
                        ? user.roles.join(", ")
                        : user.roles}
                    </td>
                  </tr>
                ))}

                {users.length === 0 && (
                  <tr>
                    <td colSpan="3">No users found.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </section>
        )}

        {/* CHANNELS */}
        {activePage === "Channels" && (
          <section>
            <h2>Create Channel</h2>

            <form onSubmit={handleCreateChannel}>
              <input
                placeholder="Admin User ID"
                value={adminUserId}
                onChange={(e) => setAdminUserId(e.target.value)}
                required
              />

              <input
                placeholder="Channel Name"
                value={channelName}
                onChange={(e) => setChannelName(e.target.value)}
                required
              />

              <button type="submit">Create Channel</button>
            </form>

            <h2>Channels List</h2>

            <button onClick={loadChannels}>Refresh Channels</button>

            <table>
              <thead>
                <tr>
                  <th>Channel ID</th>
                  <th>Channel Name</th>
                </tr>
              </thead>

              <tbody>
                {channels.map((channel) => (
                  <tr key={channel.channelId}>
                    <td>{channel.channelId}</td>
                    <td>{channel.channelName}</td>
                  </tr>
                ))}

                {channels.length === 0 && (
                  <tr>
                    <td colSpan="2">No channels found.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </section>
        )}

        {/* PERMISSIONS */}
        {activePage === "Permissions" && (
          <section>
            <h2>Assign Publisher / Subscriber</h2>

            <form onSubmit={(e) =>
              handleAssignPermission(e, "publisher")
            }>
              <h3>Assign Publisher</h3>

              <input
                placeholder="Admin User ID"
                value={adminUserId}
                onChange={(e) => setAdminUserId(e.target.value)}
                required
              />

              <select
                value={permissionChannelId}
                onChange={(e) => setPermissionChannelId(e.target.value)}
                required
              >
                <option value="">Select Channel</option>
                {channels.map((channel) => (
                  <option key={channel.channelId} value={channel.channelId}>
                    {channel.channelName}
                  </option>
                ))}
              </select>

              <select
                value={permissionUserId}
                onChange={(e) => setPermissionUserId(e.target.value)}
                required
              >
                <option value="">Select User</option>
                {users.map((user) => (
                  <option key={user.userId} value={user.userId}>
                    {user.name} ({user.userId})
                  </option>
                ))}
              </select>

              <button type="submit">Assign Publisher</button>
            </form>

            <hr />

            <form onSubmit={(e) =>
              handleAssignPermission(e, "subscriber")
            }>
              <h3>Assign Subscriber</h3>

              <input
                placeholder="Admin User ID"
                value={adminUserId}
                onChange={(e) => setAdminUserId(e.target.value)}
                required
              />

              <select
                value={permissionChannelId}
                onChange={(e) => setPermissionChannelId(e.target.value)}
                required
              >
                <option value="">Select Channel</option>
                {channels.map((channel) => (
                  <option key={channel.channelId} value={channel.channelId}>
                    {channel.channelName}
                  </option>
                ))}
              </select>

              <select
                value={permissionUserId}
                onChange={(e) => setPermissionUserId(e.target.value)}
                required
              >
                <option value="">Select User</option>
                {users.map((user) => (
                  <option key={user.userId} value={user.userId}>
                    {user.name} ({user.userId})
                  </option>
                ))}
              </select>

              <button type="submit">Assign Subscriber</button>
            </form>
          </section>
        )}

        {/* PUBLICATIONS */}
        {activePage === "Publications" && (
          <section>
            <h2>Publish Data</h2>

            <form onSubmit={handlePublish}>
              <select
                value={publishChannelId}
                onChange={(e) => setPublishChannelId(e.target.value)}
                required
              >
                <option value="">Select Channel</option>
                {channels.map((channel) => (
                  <option key={channel.channelId} value={channel.channelId}>
                    {channel.channelName}
                  </option>
                ))}
              </select>

              <input
                placeholder="Publisher User ID"
                value={publisherId}
                onChange={(e) => setPublisherId(e.target.value)}
                required
              />

              <textarea
                placeholder="Enter publication data"
                value={publishDataText}
                onChange={(e) => setPublishDataText(e.target.value)}
                required
              />

              <textarea
                placeholder="Metadata JSON"
                value={metadataText}
                onChange={(e) => setMetadataText(e.target.value)}
                required
              />

              <button type="submit">Publish Data</button>
            </form>

            <hr />

            <h2>Browse Publications</h2>

            <select
              value={selectedChannelId}
              onChange={(e) => setSelectedChannelId(e.target.value)}
            >
              <option value="">Select Channel</option>
              {channels.map((channel) => (
                <option key={channel.channelId} value={channel.channelId}>
                  {channel.channelName}
                </option>
              ))}
            </select>

            <button
              onClick={() => loadPublications(selectedChannelId)}
              disabled={!selectedChannelId}
            >
              Load Publications
            </button>

            {loading && <p>Loading publications...</p>}

            <table>
              <thead>
                <tr>
                  <th>Publication ID</th>
                  <th>Publisher ID</th>
                  <th>Status</th>
                  <th>Published At</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>
                {publications.map((publication) => (
                  <tr key={publication.publicationId}>
                    <td>{publication.publicationId}</td>
                    <td>{publication.publisherId}</td>
                    <td>{publication.status}</td>
                    <td>{publication.publishedAt}</td>
                    <td>
                      <button
                        onClick={() =>
                          handleDownload(publication.publicationId)
                        }
                      >
                        View / Download
                      </button>
                    </td>
                  </tr>
                ))}

                {!loading && publications.length === 0 && (
                  <tr>
                    <td colSpan="5">No publications found.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </section>
        )}

      </main>
    </div>
  );
}

export default App;
