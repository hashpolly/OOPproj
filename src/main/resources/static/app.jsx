const { useState, useEffect, useCallback } = React;

const EMPTY_VEHICLE_FORM = {
    vin: "",
    type: "Car",
    brand: "",
    model: "",
    year: String(new Date().getFullYear()),
    price: "",
    engineType: "GASOLINE",
    horsepower: "",
    seatingCapacity: "5",
    payloadCapacity: "10",
    gpsModel: ""
};

async function apiRequest(url, options = {}) {
    const config = {
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        },
        ...options
    };
    const response = await fetch(url, config);
    if (response.status === 204) {
        return null;
    }
    const text = await response.text();
    let data = null;
    try { data = text ? JSON.parse(text) : null; } catch (_) { data = { message: text }; }
    if (!response.ok) {
        const message = data && data.message ? data.message : "Ошибка запроса (" + response.status + ")";
        throw new Error(message);
    }
    return data;
}

function formatMoney(value) {
    if (value == null) return "-";
    return "$" + Number(value).toLocaleString("en-US", {
        minimumFractionDigits: 0,
        maximumFractionDigits: 2
    });
}

function formatDate(iso) {
    if (!iso) return "-";
    return new Date(iso).toLocaleString("ru-RU");
}

function AuthScreen({ onAuthenticated }) {
    const [profile, setProfile] = useState("USER");
    const [username, setUsername] = useState("user");
    const [password, setPassword] = useState("user12345");
    const [error, setError] = useState("");
    const [busy, setBusy] = useState(false);

    const submit = async (event) => {
        event.preventDefault();
        setBusy(true);
        setError("");
        try {
            const account = await apiRequest("/api/auth/login", {
                method: "POST",
                body: JSON.stringify({ username, password })
            });
            onAuthenticated(account);
        } catch (err) {
            setError(err.message);
        } finally {
            setBusy(false);
        }
    };

    return (
        <main className="auth-page">
            <form className="auth-card" onSubmit={submit}>
                <div className="eyebrow">Fleet Management System</div>
                <h1>Вход в систему</h1>
                <p>Выберите профиль для входа.</p>
                <div className="profile-switch">
                    <button type="button" className={profile === "USER" ? "active" : ""} onClick={() => {
                        setProfile("USER"); setUsername("user"); setPassword("user12345"); setError("");
                    }}>Пользователь</button>
                    <button type="button" className={profile === "ADMIN" ? "active" : ""} onClick={() => {
                        setProfile("ADMIN"); setUsername("admin"); setPassword("admin12345"); setError("");
                    }}>Администратор</button>
                </div>
                <label className="auth-label">Имя пользователя</label>
                <input autoComplete="username" required minLength="3" maxLength="40" value={username}
                    onChange={(event) => setUsername(event.target.value)} />
                <label className="auth-label">Пароль</label>
                <input type="password" autoComplete="current-password"
                    required minLength="8" value={password} onChange={(event) => setPassword(event.target.value)} />
                {error && <div className="auth-error">{error}</div>}
                <button className="btn btn-primary auth-submit" disabled={busy}>
                    {busy ? "Подождите…" : "Войти"}
                </button>
            </form>
        </main>
    );
}

function App() {
    const [portal, setPortal] = useState("customer");
    const [customerTab, setCustomerTab] = useState("catalog");
    const [adminTab, setAdminTab] = useState("vehicles");

    const [vehicles, setVehicles] = useState([]);
    const [stats, setStats] = useState(null);
    const [equipmentList, setEquipmentList] = useState([]);
    const [requests, setRequests] = useState([]);
    const [loading, setLoading] = useState(false);

    const [filterType, setFilterType] = useState("ALL");
    const [sortBy, setSortBy] = useState("vin");
    const [maxPrice, setMaxPrice] = useState("");
    const [vinSearch, setVinSearch] = useState("");

    const [reqStatusFilter, setReqStatusFilter] = useState("ALL");
    const [reqVinFilter, setReqVinFilter] = useState("");
    const [mechanicName, setMechanicName] = useState("Алексей");

    const [newEqName, setNewEqName] = useState("");
    const [newEqDesc, setNewEqDesc] = useState("");

    const [vehicleModal, setVehicleModal] = useState(null);
    const [vehicleForm, setVehicleForm] = useState(EMPTY_VEHICLE_FORM);
    const [equipmentModalVehicle, setEquipmentModalVehicle] = useState(null);
    const [selectedEqIds, setSelectedEqIds] = useState([]);
    const [maintenanceModalOpen, setMaintenanceModalOpen] = useState(false);
    const [reqForm, setReqForm] = useState({ vehicleVin: "", clientName: "", issueDescription: "" });
    const [diagResult, setDiagResult] = useState(null);
    const [toast, setToast] = useState(null);
    const [currentUser, setCurrentUser] = useState(null);
    const [authLoading, setAuthLoading] = useState(true);

    const showToast = useCallback((type, message) => {
        setToast({ type, message });
    }, []);

    useEffect(() => {
        if (!toast) return;
        const timer = setTimeout(() => setToast(null), 4500);
        return () => clearTimeout(timer);
    }, [toast]);

    const loadStats = useCallback(async () => {
        try {
            const data = await apiRequest("/api/vehicles/stats");
            setStats(data);
        } catch (err) {
            showToast("error", err.message);
        }
    }, [showToast]);

    const loadEquipment = useCallback(async () => {
        try {
            const data = await apiRequest("/api/equipment");
            setEquipmentList(data);
        } catch (err) {
            showToast("error", err.message);
        }
    }, [showToast]);

    const loadVehicles = useCallback(async () => {
        setLoading(true);
        try {
            const trimmedVin = vinSearch.trim();
            if (trimmedVin) {
                const one = await apiRequest("/api/vehicles/" + encodeURIComponent(trimmedVin));
                setVehicles([one]);
            } else {
                const params = new URLSearchParams();
                if (sortBy) params.set("sort", sortBy);
                if (filterType && filterType !== "ALL") params.set("type", filterType);
                const normalizedMax = maxPrice.trim().replace(",", ".");
                if (normalizedMax !== "" && !Number.isNaN(Number(normalizedMax))) {
                    params.set("maxPrice", normalizedMax);
                }
                const list = await apiRequest("/api/vehicles?" + params.toString());
                setVehicles(list);
            }
        } catch (err) {
            setVehicles([]);
            showToast("error", err.message);
        } finally {
            setLoading(false);
        }
    }, [vinSearch, sortBy, filterType, maxPrice, showToast]);

    const loadRequests = useCallback(async () => {
        try {
            const params = new URLSearchParams();
            if (reqStatusFilter && reqStatusFilter !== "ALL") params.set("status", reqStatusFilter);
            if (reqVinFilter.trim()) params.set("vin", reqVinFilter.trim());
            const list = await apiRequest("/api/maintenance?" + params.toString());
            setRequests(list);
        } catch (err) {
            showToast("error", err.message);
        }
    }, [reqStatusFilter, reqVinFilter, showToast]);

    const refreshAll = useCallback(async () => {
        await Promise.all([loadStats(), loadEquipment(), loadVehicles(), loadRequests()]);
    }, [loadStats, loadEquipment, loadVehicles, loadRequests]);

    useEffect(() => {
        apiRequest("/api/auth/me")
            .then((account) => {
                if (account) {
                    setCurrentUser(account);
                    if (account.role === "ADMIN") setPortal("admin");
                }
            })
            .catch(() => {})
            .finally(() => setAuthLoading(false));
    }, []);

    useEffect(() => {
        if (authLoading) return;
        loadStats();
        loadEquipment();
    }, [authLoading, loadStats, loadEquipment]);

    useEffect(() => {
        if (!authLoading && currentUser) loadVehicles();
    }, [authLoading, currentUser, loadVehicles]);

    useEffect(() => {
        if (!authLoading && currentUser?.role === "ADMIN") loadRequests();
    }, [authLoading, currentUser, loadRequests]);

    const handleAuthenticated = (account) => {
        setCurrentUser(account);
        setPortal(account.role === "ADMIN" ? "admin" : "customer");
    };

    const handleLogout = async () => {
        try { await apiRequest("/api/auth/logout", { method: "POST" }); } catch (_) {}
        setCurrentUser(null);
        setRequests([]);
        setStats(null);
        setPortal("customer");
    };

    const openCreateVehicle = () => {
        setVehicleForm({ ...EMPTY_VEHICLE_FORM });
        setVehicleModal({ mode: "create" });
    };

    const openEditVehicle = (v) => {
        setVehicleForm({
            vin: v.vin,
            type: v.type,
            brand: v.brand,
            model: v.model,
            year: String(v.year),
            price: String(v.price),
            engineType: v.engineType,
            horsepower: String(v.horsepower),
            seatingCapacity: String(v.seatingCapacity || 5),
            payloadCapacity: String(v.payloadCapacity || 10),
            gpsModel: v.gpsModel || ""
        });
        setVehicleModal({ mode: "edit", vin: v.vin });
    };

    const handleSaveVehicle = async (e) => {
        e.preventDefault();
        const isCar = vehicleForm.type === "Car";
        const payload = {
            vin: vehicleForm.vin.trim(),
            type: vehicleForm.type,
            brand: vehicleForm.brand.trim(),
            model: vehicleForm.model.trim(),
            year: Number(vehicleForm.year),
            price: Number(String(vehicleForm.price).replace(",", ".")),
            engineType: vehicleForm.engineType,
            horsepower: Number(vehicleForm.horsepower),
            seatingCapacity: isCar ? Number(vehicleForm.seatingCapacity) : 0,
            isElectric: isCar && vehicleForm.engineType === "ELECTRIC",
            payloadCapacity: isCar ? 0 : Number(String(vehicleForm.payloadCapacity).replace(",", ".")),
            gpsModel: vehicleForm.gpsModel.trim() || null
        };

        try {
            if (vehicleModal.mode === "create") {
                await apiRequest("/api/vehicles", {
                    method: "POST",
                    body: JSON.stringify(payload)
                });
                showToast("success", "Транспортное средство добавлено");
            } else {
                await apiRequest("/api/vehicles/" + encodeURIComponent(vehicleModal.vin), {
                    method: "PUT",
                    body: JSON.stringify(payload)
                });
                showToast("success", "Данные обновлены");
            }
            setVehicleModal(null);
            await refreshAll();
        } catch (err) {
            showToast("error", err.message);
        }
    };

    const handleDeleteVehicle = async (vin) => {
        if (!window.confirm("Удалить транспортное средство " + vin + " и все связанные заявки?")) {
            return;
        }
        try {
            await apiRequest("/api/vehicles/" + encodeURIComponent(vin), { method: "DELETE" });
            showToast("success", "Машина " + vin + " удалена");
            await refreshAll();
        } catch (err) {
            showToast("error", err.message);
        }
    };

    const handleDiagnostics = async (vin) => {
        try {
            const res = await apiRequest("/api/vehicles/" + encodeURIComponent(vin) + "/diagnostics", {
                method: "POST"
            });
            setDiagResult(res);
        } catch (err) {
            showToast("error", err.message);
        }
    };

    const openEquipmentModal = (v) => {
        setEquipmentModalVehicle(v);
        setSelectedEqIds((v.equipment || []).map((e) => e.id));
    };

    const toggleEqId = (id, list, setter) => {
        if (list.includes(id)) {
            setter(list.filter((item) => item !== id));
        } else {
            setter([...list, id]);
        }
    };

    const handleSaveAssignedEquipment = async () => {
        try {
            await apiRequest(
                "/api/vehicles/" + encodeURIComponent(equipmentModalVehicle.vin) + "/equipment",
                {
                    method: "PUT",
                    body: JSON.stringify({ equipmentIds: selectedEqIds })
                }
            );
            setEquipmentModalVehicle(null);
            showToast("success", "Оснащение обновлено");
            await loadVehicles();
        } catch (err) {
            showToast("error", err.message);
        }
    };

    const openMaintenanceModal = (vin = "") => {
        setReqForm({
            vehicleVin: vin || (vehicles[0] ? vehicles[0].vin : ""),
            clientName: "",
            issueDescription: ""
        });
        setMaintenanceModalOpen(true);
    };

    const handleSubmitRequest = async (e) => {
        e.preventDefault();
        try {
            const created = await apiRequest("/api/maintenance", {
                method: "POST",
                body: JSON.stringify(reqForm)
            });
            setMaintenanceModalOpen(false);
            showToast("success", "Заявка #" + created.requestCode + " принята в очередь");
            await Promise.all(currentUser?.role === "ADMIN" ? [loadStats(), loadRequests()] : [loadStats()]);
        } catch (err) {
            showToast("error", err.message);
        }
    };

    const handleProcessNext = async () => {
        try {
            const res = await apiRequest("/api/maintenance/process-next", {
                method: "POST",
                body: JSON.stringify({ mechanicName })
            });
            showToast("success", "Обработана заявка " + res.requestCode + " (" + formatMoney(res.maintenanceCost) + ")");
            await Promise.all([loadStats(), loadRequests()]);
        } catch (err) {
            showToast("error", err.message);
        }
    };

    const handleCompleteRequest = async (id) => {
        try {
            const res = await apiRequest("/api/maintenance/" + id + "/complete", {
                method: "POST",
                body: JSON.stringify({ mechanicName })
            });
            showToast("success", "Заявка " + res.requestCode + " выполнена");
            await Promise.all([loadStats(), loadRequests()]);
        } catch (err) {
            showToast("error", err.message);
        }
    };

    const handleDeleteRequest = async (id) => {
        try {
            await apiRequest("/api/maintenance/" + id, { method: "DELETE" });
            showToast("success", "Заявка удалена");
            await Promise.all([loadStats(), loadRequests()]);
        } catch (err) {
            showToast("error", err.message);
        }
    };

    const handleAddEquipment = async (e) => {
        e.preventDefault();
        try {
            await apiRequest("/api/equipment", {
                method: "POST",
                body: JSON.stringify({ name: newEqName, description: newEqDesc })
            });
            setNewEqName("");
            setNewEqDesc("");
            showToast("success", "Оснащение добавлено в справочник");
            await loadEquipment();
        } catch (err) {
            showToast("error", err.message);
        }
    };

    const handleDeleteEquipment = async (id) => {
        try {
            await apiRequest("/api/equipment/" + id, { method: "DELETE" });
            showToast("success", "Позиция оснащения удалена");
            await Promise.all([loadEquipment(), loadVehicles()]);
        } catch (err) {
            showToast("error", err.message);
        }
    };

    const renderVehicleFilterBar = () => (
        <div className="panel">
            <div className="toolbar">
                <div className="field">
                    <label>Поиск по VIN</label>
                    <input
                        type="text"
                        placeholder="Например: VIN-1"
                        value={vinSearch}
                        onChange={(e) => setVinSearch(e.target.value)}
                    />
                </div>
                <div className="field compact">
                    <label>Тип ТС</label>
                    <select value={filterType} onChange={(e) => setFilterType(e.target.value)}>
                        <option value="ALL">Все</option>
                        <option value="Car">Легковые (Car)</option>
                        <option value="Truck">Грузовые (Truck)</option>
                    </select>
                </div>
                <div className="field compact">
                    <label>Макс. цена ($)</label>
                    <input
                        type="text"
                        inputMode="decimal"
                        placeholder="Любая"
                        value={maxPrice}
                        onChange={(e) => setMaxPrice(e.target.value)}
                    />
                </div>
                <div className="field compact">
                    <label>Сортировка</label>
                    <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
                        <option value="vin">По VIN</option>
                        <option value="price">По цене</option>
                        <option value="year">По году (сначала новые)</option>
                        <option value="efficiency">По расходу</option>
                    </select>
                </div>
                <button
                    className="btn btn-secondary"
                    onClick={() => {
                        setVinSearch("");
                        setFilterType("ALL");
                        setMaxPrice("");
                        setSortBy("vin");
                    }}
                >
                    Сбросить
                </button>
            </div>
        </div>
    );

    const renderVehicleCards = (isAdmin) => {
        if (loading) {
            return <div className="empty-state">Загрузка автопарка...</div>;
        }
        if (vehicles.length === 0) {
            return <div className="panel empty-state">Транспортные средства не найдены</div>;
        }
        return (
            <div className="vehicle-grid">
                {vehicles.map((v) => (
                    <article key={v.vin} className="vehicle-card">
                        <div className="card-top">
                            <div>
                                <div className="vehicle-title">{v.brand} {v.model}</div>
                                <div className="badge-row">
                                    <span className="badge">{v.vin}</span>
                                    <span className={"badge " + (v.type === "Truck" ? "badge-truck" : "badge-car")}>
                                        {v.type}
                                    </span>
                                    <span className="badge">{v.year}</span>
                                    {v.isElectric && <span className="badge badge-electric">EV</span>}
                                </div>
                            </div>
                            <div className="vehicle-price">{formatMoney(v.price)}</div>
                        </div>

                        <div className="specs">
                            <div className="spec-item">
                                <span>Двигатель</span>
                                {v.engineType} · {v.horsepower} л.с.
                            </div>
                            <div className="spec-item">
                                <span>{v.type === "Truck" ? "Грузоподъёмность" : "Места"}</span>
                                {v.type === "Truck" ? v.payloadCapacity + " т" : v.seatingCapacity + " мест"}
                            </div>
                            <div className="spec-item">
                                <span>Расход топлива</span>
                                {v.fuelEfficiency === 0 ? "0 (Электро)" : v.fuelEfficiency.toFixed(1) + " л/100км"}
                            </div>
                            <div className="spec-item">
                                <span>Стоимость ТО / GPS</span>
                                {formatMoney(v.maintenanceCost)} · {v.gpsModel || "Нет GPS"}
                            </div>
                        </div>

                        <div className="equipment-tags">
                            {(v.equipment || []).length === 0 ? (
                                <span className="stat-sub">Без доп. оснащения</span>
                            ) : (
                                v.equipment.map((eq) => (
                                    <span key={eq.id} className="eq-tag">{eq.name}</span>
                                ))
                            )}
                        </div>

                        <div className="card-actions">
                            {isAdmin ? (
                                <>
                                    <button className="btn btn-secondary btn-sm" onClick={() => handleDiagnostics(v.vin)}>
                                        Диагностика
                                    </button>
                                    <button className="btn btn-secondary btn-sm" onClick={() => openEquipmentModal(v)}>
                                        Оснащение
                                    </button>
                                    <button className="btn btn-secondary btn-sm" onClick={() => openEditVehicle(v)}>
                                        Изменить
                                    </button>
                                    <button className="btn btn-danger btn-sm" onClick={() => handleDeleteVehicle(v.vin)}>
                                        Удалить
                                    </button>
                                </>
                            ) : (
                                <button className="btn btn-primary btn-sm" onClick={() => openMaintenanceModal(v.vin)}>
                                    Записаться на ТО
                                </button>
                            )}
                        </div>
                    </article>
                ))}
            </div>
        );
    };

    const renderRequestsList = (isAdmin) => {
        if (requests.length === 0) {
            return <div className="panel empty-state">Заявок на обслуживание нет</div>;
        }
        return (
            <div className="list-stack">
                {requests.map((r) => (
                    <div key={r.id} className="request-card">
                        <div className="request-info">
                            <div className="request-header">
                                <strong>#{r.requestCode}</strong>
                                <span className="badge">{r.vehicleVin}</span>
                                <span className={"badge " + (r.status === "COMPLETED" ? "badge-completed" : "badge-pending")}>
                                    {r.status}
                                </span>
                                <span className="stat-sub">Клиент: {r.clientName}</span>
                            </div>
                            <div>{r.issueDescription}</div>
                            <div className="request-meta">
                                Создана: {formatDate(r.createdAt)}
                                {r.status === "COMPLETED" && (
                                    <>
                                        {" · "}Механик: {r.mechanicName}
                                        {" · "}Стоимость: {formatMoney(r.maintenanceCost)}
                                        {" · "}Завершена: {formatDate(r.completedAt)}
                                        <br />
                                        Отчёт: {r.maintenanceNotes}
                                    </>
                                )}
                            </div>
                        </div>
                        {isAdmin && (
                            <div className="header-actions">
                                {r.status === "PENDING" && (
                                    <button className="btn btn-success btn-sm" onClick={() => handleCompleteRequest(r.id)}>
                                        Выполнить
                                    </button>
                                )}
                                <button className="btn btn-danger btn-sm" onClick={() => handleDeleteRequest(r.id)}>
                                    Удалить
                                </button>
                            </div>
                        )}
                    </div>
                ))}
            </div>
        );
    };

    if (authLoading) {
        return <div className="auth-loading">Загрузка…</div>;
    }
    if (!currentUser) {
        return <AuthScreen onAuthenticated={handleAuthenticated} />;
    }

    return (
        <div className="app-container">
            <header className="header">
                <div className="header-title">
                    <h1>Fleet Management System</h1>
                    <p>
                        {portal === "customer"
                            ? "Клиентский портал: просмотр каталога и подача заявок на ТО"
                            : "Панель администратора: управление автопарком, очередью ТО и оснащением"}
                    </p>
                </div>
                <div className="header-actions">
                    <span className="account-badge">{currentUser.username} · {currentUser.role === "ADMIN" ? "Администратор" : "Пользователь"}</span>
                    {currentUser.role === "ADMIN" && <div className="role-switch">
                        <button className={"role-btn" + (portal === "customer" ? " active" : "")}
                            onClick={() => setPortal("customer")}>Клиентский вид</button>
                        <button className={"role-btn" + (portal === "admin" ? " active" : "")}
                            onClick={() => setPortal("admin")}>Администратор</button>
                    </div>}
                    <button className="btn btn-secondary" onClick={handleLogout}>Выйти</button>
                    {portal === "customer" ? (
                        <button className="btn btn-primary" onClick={() => openMaintenanceModal()}>
                            + Подать заявку на ТО
                        </button>
                    ) : (
                        <button className="btn btn-primary" onClick={openCreateVehicle}>
                            + Добавить авто
                        </button>
                    )}
                </div>
            </header>

            {portal === "customer" ? (
                <>
                    <nav className="tabs">
                        <button
                            className={"tab-btn" + (customerTab === "catalog" ? " active" : "")}
                            onClick={() => setCustomerTab("catalog")}
                        >
                            Каталог автопарка ({vehicles.length})
                        </button>
                        {currentUser.role === "ADMIN" && <button
                            className={"tab-btn" + (customerTab === "requests" ? " active" : "")}
                            onClick={() => setCustomerTab("requests")}
                        >
                            Статус заявок ({requests.length})
                        </button>}
                    </nav>

                    {customerTab === "catalog" && (
                        <>
                            {renderVehicleFilterBar()}
                            {renderVehicleCards(false)}
                        </>
                    )}

                    {currentUser.role === "ADMIN" && customerTab === "requests" && (
                        <>
                            <div className="panel">
                                <div className="toolbar">
                                    <div className="field compact">
                                        <label>Статус</label>
                                        <select value={reqStatusFilter} onChange={(e) => setReqStatusFilter(e.target.value)}>
                                            <option value="ALL">Все</option>
                                            <option value="PENDING">В очереди (PENDING)</option>
                                            <option value="COMPLETED">Выполнены (COMPLETED)</option>
                                        </select>
                                    </div>
                                    <div className="field">
                                        <label>Фильтр по VIN</label>
                                        <input
                                            type="text"
                                            placeholder="Введите VIN автомобиля"
                                            value={reqVinFilter}
                                            onChange={(e) => setReqVinFilter(e.target.value)}
                                        />
                                    </div>
                                    <button className="btn btn-primary" onClick={() => openMaintenanceModal()}>
                                        + Новая заявка
                                    </button>
                                </div>
                            </div>
                            {renderRequestsList(false)}
                        </>
                    )}
                </>
            ) : (
                <>
                    {stats && (
                        <section className="stats-grid">
                            <div className="stat-card">
                                <div className="stat-label">Всего в автопарке</div>
                                <div className="stat-value">{stats.totalVehicles}</div>
                                <div className="stat-sub">
                                    Легковых: {stats.countByType?.Car ?? 0} · Грузовых: {stats.countByType?.Truck ?? 0}
                                </div>
                            </div>
                            <div className="stat-card">
                                <div className="stat-label">Стоимость автопарка</div>
                                <div className="stat-value">{formatMoney(stats.totalFleetValue)}</div>
                                <div className="stat-sub">Суммарная оценка всех ТС</div>
                            </div>
                            <div className="stat-card">
                                <div className="stat-label">Очередь на ТО</div>
                                <div className="stat-value">{stats.pendingRequests}</div>
                                <div className="stat-sub">Ожидают обработки</div>
                            </div>
                            <div className="stat-card">
                                <div className="stat-label">Выполнено ТО</div>
                                <div className="stat-value">{stats.completedRequests}</div>
                                <div className="stat-sub">Завершённые заявки</div>
                            </div>
                        </section>
                    )}

                    <nav className="tabs">
                        <button
                            className={"tab-btn" + (adminTab === "vehicles" ? " active" : "")}
                            onClick={() => setAdminTab("vehicles")}
                        >
                            Автопарк ({vehicles.length})
                        </button>
                        <button
                            className={"tab-btn" + (adminTab === "maintenance" ? " active" : "")}
                            onClick={() => setAdminTab("maintenance")}
                        >
                            Очередь ТО ({requests.length})
                        </button>
                        <button
                            className={"tab-btn" + (adminTab === "equipment" ? " active" : "")}
                            onClick={() => setAdminTab("equipment")}
                        >
                            Справочник оснащения ({equipmentList.length})
                        </button>
                    </nav>

                    {adminTab === "vehicles" && (
                        <>
                            {renderVehicleFilterBar()}
                            {renderVehicleCards(true)}
                        </>
                    )}

                    {adminTab === "maintenance" && (
                        <>
                            <div className="panel">
                                <div className="toolbar">
                                    <div className="field compact">
                                        <label>Фильтр по статусу</label>
                                        <select value={reqStatusFilter} onChange={(e) => setReqStatusFilter(e.target.value)}>
                                            <option value="ALL">Все заявки</option>
                                            <option value="PENDING">В очереди (PENDING)</option>
                                            <option value="COMPLETED">Выполнено (COMPLETED)</option>
                                        </select>
                                    </div>
                                    <div className="field compact">
                                        <label>Фильтр по VIN</label>
                                        <input
                                            type="text"
                                            placeholder="Все машины"
                                            value={reqVinFilter}
                                            onChange={(e) => setReqVinFilter(e.target.value)}
                                        />
                                    </div>
                                    <div className="field">
                                        <label>Имя механика</label>
                                        <input
                                            type="text"
                                            value={mechanicName}
                                            onChange={(e) => setMechanicName(e.target.value)}
                                            placeholder="Имя механика"
                                        />
                                    </div>
                                    <button className="btn btn-success" onClick={handleProcessNext}>
                                        Обработать следующую
                                    </button>
                                </div>
                            </div>
                            {renderRequestsList(true)}
                        </>
                    )}

                    {adminTab === "equipment" && (
                        <>
                            <form className="panel toolbar" onSubmit={handleAddEquipment}>
                                <div className="field">
                                    <label>Название оснащения</label>
                                    <input
                                        type="text"
                                        required
                                        placeholder="Например: Rear Camera"
                                        value={newEqName}
                                        onChange={(e) => setNewEqName(e.target.value)}
                                    />
                                </div>
                                <div className="field">
                                    <label>Описание</label>
                                    <input
                                        type="text"
                                        placeholder="Краткое описание"
                                        value={newEqDesc}
                                        onChange={(e) => setNewEqDesc(e.target.value)}
                                    />
                                </div>
                                <button type="submit" className="btn btn-primary">
                                    + Добавить в справочник
                                </button>
                            </form>

                            <div className="panel">
                                <table className="equipment-table">
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Название</th>
                                            <th>Описание</th>
                                            <th>Действие</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {equipmentList.map((eq) => (
                                            <tr key={eq.id}>
                                                <td>{eq.id}</td>
                                                <td><strong>{eq.name}</strong></td>
                                                <td className="stat-sub">{eq.description || "-"}</td>
                                                <td>
                                                    <button
                                                        className="btn btn-danger btn-sm"
                                                        onClick={() => handleDeleteEquipment(eq.id)}
                                                    >
                                                        Удалить
                                                    </button>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        </>
                    )}
                </>
            )}

            {vehicleModal && (
                <div className="modal-backdrop" onClick={() => setVehicleModal(null)}>
                    <div className="modal" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h2>{vehicleModal.mode === "create" ? "Новое транспортное средство" : "Редактировать " + vehicleModal.vin}</h2>
                            <button className="btn btn-secondary btn-sm" onClick={() => setVehicleModal(null)}>✕</button>
                        </div>
                        <form onSubmit={handleSaveVehicle}>
                            <div className="form-grid">
                                <div className="field">
                                    <label>VIN</label>
                                    <input
                                        type="text"
                                        required
                                        disabled={vehicleModal.mode === "edit"}
                                        value={vehicleForm.vin}
                                        onChange={(e) => setVehicleForm({ ...vehicleForm, vin: e.target.value })}
                                    />
                                </div>
                                <div className="field">
                                    <label>Тип ТС</label>
                                    <select
                                        value={vehicleForm.type}
                                        onChange={(e) => setVehicleForm({ ...vehicleForm, type: e.target.value })}
                                    >
                                        <option value="Car">Car (Легковой)</option>
                                        <option value="Truck">Truck (Грузовик)</option>
                                    </select>
                                </div>
                                <div className="field">
                                    <label>Бренд</label>
                                    <input
                                        type="text"
                                        required
                                        value={vehicleForm.brand}
                                        onChange={(e) => setVehicleForm({ ...vehicleForm, brand: e.target.value })}
                                    />
                                </div>
                                <div className="field">
                                    <label>Модель</label>
                                    <input
                                        type="text"
                                        required
                                        value={vehicleForm.model}
                                        onChange={(e) => setVehicleForm({ ...vehicleForm, model: e.target.value })}
                                    />
                                </div>
                                <div className="field">
                                    <label>Год выпуска</label>
                                    <input
                                        type="text"
                                        inputMode="numeric"
                                        required
                                        value={vehicleForm.year}
                                        onChange={(e) => setVehicleForm({ ...vehicleForm, year: e.target.value })}
                                    />
                                </div>
                                <div className="field">
                                    <label>Цена ($)</label>
                                    <input
                                        type="text"
                                        inputMode="decimal"
                                        required
                                        value={vehicleForm.price}
                                        onChange={(e) => setVehicleForm({ ...vehicleForm, price: e.target.value })}
                                    />
                                </div>
                                <div className="field">
                                    <label>Тип двигателя</label>
                                    <select
                                        value={vehicleForm.engineType}
                                        onChange={(e) => setVehicleForm({ ...vehicleForm, engineType: e.target.value })}
                                    >
                                        <option value="GASOLINE">GASOLINE</option>
                                        <option value="DIESEL">DIESEL</option>
                                        <option value="ELECTRIC">ELECTRIC</option>
                                    </select>
                                </div>
                                <div className="field">
                                    <label>Мощность (л.с.)</label>
                                    <input
                                        type="text"
                                        inputMode="numeric"
                                        required
                                        value={vehicleForm.horsepower}
                                        onChange={(e) => setVehicleForm({ ...vehicleForm, horsepower: e.target.value })}
                                    />
                                </div>

                                {vehicleForm.type === "Car" ? (
                                    <div className="field">
                                        <label>Количество мест</label>
                                        <input
                                            type="text"
                                            inputMode="numeric"
                                            required
                                            value={vehicleForm.seatingCapacity}
                                            onChange={(e) => setVehicleForm({ ...vehicleForm, seatingCapacity: e.target.value })}
                                        />
                                    </div>
                                ) : (
                                    <div className="field">
                                        <label>Грузоподъёмность (т)</label>
                                        <input
                                            type="text"
                                            inputMode="decimal"
                                            required
                                            value={vehicleForm.payloadCapacity}
                                            onChange={(e) => setVehicleForm({ ...vehicleForm, payloadCapacity: e.target.value })}
                                        />
                                    </div>
                                )}

                                <div className="field">
                                    <label>GPS-навигатор (необязательно)</label>
                                    <input
                                        type="text"
                                        placeholder="Модель GPS"
                                        value={vehicleForm.gpsModel}
                                        onChange={(e) => setVehicleForm({ ...vehicleForm, gpsModel: e.target.value })}
                                    />
                                </div>
                            </div>
                            <div className="modal-footer">
                                <button type="button" className="btn btn-secondary" onClick={() => setVehicleModal(null)}>
                                    Отмена
                                </button>
                                <button type="submit" className="btn btn-primary">
                                    Сохранить
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {equipmentModalVehicle && (
                <div className="modal-backdrop" onClick={() => setEquipmentModalVehicle(null)}>
                    <div className="modal" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h2>Оснащение: {equipmentModalVehicle.brand} {equipmentModalVehicle.model}</h2>
                            <button className="btn btn-secondary btn-sm" onClick={() => setEquipmentModalVehicle(null)}>✕</button>
                        </div>
                        <div className="list-stack">
                            {equipmentList.map((eq) => (
                                <label key={eq.id} className="checkbox-row">
                                    <input
                                        type="checkbox"
                                        checked={selectedEqIds.includes(eq.id)}
                                        onChange={() => toggleEqId(eq.id, selectedEqIds, setSelectedEqIds)}
                                    />
                                    <div>
                                        <strong>{eq.name}</strong>
                                        <div className="stat-sub">{eq.description}</div>
                                    </div>
                                </label>
                            ))}
                        </div>
                        <div className="modal-footer">
                            <button className="btn btn-secondary" onClick={() => setEquipmentModalVehicle(null)}>
                                Отмена
                            </button>
                            <button className="btn btn-primary" onClick={handleSaveAssignedEquipment}>
                                Применить
                            </button>
                        </div>
                    </div>
                </div>
            )}

            {maintenanceModalOpen && (
                <div className="modal-backdrop" onClick={() => setMaintenanceModalOpen(false)}>
                    <div className="modal" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h2>Новая заявка на обслуживание</h2>
                            <button className="btn btn-secondary btn-sm" onClick={() => setMaintenanceModalOpen(false)}>✕</button>
                        </div>
                        <form onSubmit={handleSubmitRequest}>
                            <div className="form-grid">
                                <div className="field full">
                                    <label>Автомобиль (VIN)</label>
                                    <select
                                        required
                                        value={reqForm.vehicleVin}
                                        onChange={(e) => setReqForm({ ...reqForm, vehicleVin: e.target.value })}
                                    >
                                        {vehicles.map((v) => (
                                            <option key={v.vin} value={v.vin}>
                                                {v.vin} — {v.brand} {v.model} ({v.year})
                                            </option>
                                        ))}
                                    </select>
                                </div>
                                <div className="field full">
                                    <label>Имя клиента</label>
                                    <input
                                        type="text"
                                        required
                                        value={reqForm.clientName}
                                        onChange={(e) => setReqForm({ ...reqForm, clientName: e.target.value })}
                                    />
                                </div>
                                <div className="field full">
                                    <label>Описание проблемы</label>
                                    <textarea
                                        required
                                        value={reqForm.issueDescription}
                                        onChange={(e) => setReqForm({ ...reqForm, issueDescription: e.target.value })}
                                    />
                                </div>
                            </div>
                            <div className="modal-footer">
                                <button type="button" className="btn btn-secondary" onClick={() => setMaintenanceModalOpen(false)}>
                                    Отмена
                                </button>
                                <button type="submit" className="btn btn-primary">
                                    Отправить заявку
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {diagResult && (
                <div className="modal-backdrop" onClick={() => setDiagResult(null)}>
                    <div className="modal" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h2>Диагностика: {diagResult.vehicleName}</h2>
                            <button className="btn btn-secondary btn-sm" onClick={() => setDiagResult(null)}>✕</button>
                        </div>
                        <p className="stat-sub">VIN: {diagResult.vin} · Сканер: {diagResult.scannerName}</p>
                        <div className="diag-box">{diagResult.report}</div>
                        <div className="modal-footer">
                            <button className="btn btn-primary" onClick={() => setDiagResult(null)}>Закрыть</button>
                        </div>
                    </div>
                </div>
            )}

            {toast && (
                <div className={"toast " + (toast.type === "error" ? "toast-error" : "toast-success")}>
                    <span>{toast.message}</span>
                    <button className="btn btn-secondary btn-sm" onClick={() => setToast(null)}>✕</button>
                </div>
            )}
        </div>
    );
}

const root = ReactDOM.createRoot(document.getElementById("root"));
root.render(<App />);
