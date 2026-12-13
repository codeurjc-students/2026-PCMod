# <img src="./img/favicon.ico" width=30 height=30 style="vertical-align: middle"> Application execution

To run PCMod without clonning the repository you can use the Docker OCI artifact published on Docker Hub.

## ⚙️ Requirements by OS

Ensure that Docker Desktop (Windows and MacOS) or Docker and Docker Compose (Linux) are installed. You can verify this by running:
```
docker --version
docker compose version
```

If either command returns an error, follow the instalation steps for your operating system.

### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/windows11/windows11-original.svg" widht="20" height="20" style="vertical-align: bottom"/> Windows

[Download and install Docker Desktop on Windows](https://docs.docker.com/desktop/setup/install/windows-install/)

### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/apple/apple-original.svg" width="30" height="30" style="vertical-align: bottom"/> Mac

[Download and install Docker Desktop on Mac](https://docs.docker.com/desktop/setup/install/mac-install/)

### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/linux/linux-original.svg" width="30" height="30" style="vertical-align: middle"/> Linux

[Download and install Docker Engine on Linux](https://docs.docker.com/engine/install)

[Download and install Docker Compose on Linux](https://docs.docker.com/compose/install/linux/)

## 📄 Sample Data of PCMod

PCMod provides a collection of sample data for each entity:

* Components: 12 PC components, covering all ComponentType values, including items with and without reviews, and with high stock, low stock or no stock.
* Users: 2 user accounts- one standard and one administrator ([See Access credentials](#-access-credentials))
* Reviews: 4 reviews across different PC components submitted by both users.
* Orders: 2 orders, one placed by the standard user and one by the administrator.
* Cart: 1 cart containing 2 products, owned by the standard user.

## 🔐 Access Credentials

PCMod provides two example accounts:

| Email | Password | Role |
|-------|----------|------|
| user@example.com | userpass | REGISTERED_USER |
| admin@example.com | adminpass | REGISTERED_USER & ADMIN |

## 🖥️ Application Run

PCMod can be execute with either a default or a personalized configuration:

### 🛠️ Default Configuration

The PCMod Docker OCI artifact can be started into two ways using the default configuration:

#### 🗄️ Run initializing the database (first time)

Execute the following command in a terminal:

```
DB_MODE=create docker compose -f oci://jaimeeg5/pcmod-compose:[version] up
```

#### 📄 Run without initializing the database

Execute the following command in a terminal:

```
docker compose -f oci://jaimeeg5/pcmod-compose:[version] up
```

### ⚙️ Personalized Configuration

If you want to provide custom configuration values instead of using the defaults, follow these steps:

Create a `.env` file in the directory from which you plan to run PCMod with your desired configuration values:

```
DB_URL=jdbc:mysql://db/[database_name]?createDatabaseIfNotExist=true
DB_NAME=[database_name]
DB_USERNAME=[database_username]
DB_PASSWORD=[database_password]
APP_ADMIN_PASSWORD=[BCrypt Hashed Admin Password]
APP_USER_PASSWORD=[BCrypt Hashed Standard User Password]
```

**NOTE:** *When specifying BCrypt hashes, escape each $ character by doubling it ($$) to prevent Docker Compose from interpreting it as a variable interpolation.*

The PCMod Docker OCI artifact can be started in two ways using a personalized configuration:

#### 🗄️ Run initializing the database (first time)

Execute the following command in a terminal inside the directory containing the `.env` file:

```
DB_MODE=create docker compose --env-file .env -f oci://jaimeeg5/pcmod-compose:[version] up
```

#### 📄 Run without initializing the database

Execute the following command in a terminal inside the directory containing the `.env` file:

```
docker compose --env-file .env -f oci://jaimeeg5/pcmod-compose:[version] up
```

### 🌐 Web Access

Once the application is running, regardless of the configuration mode, open the following URL in a browser to access PCMod:

```
https://localhost/
```
**⚠️ NOTE:** *The browser may display a security warning due to the self-signed certificate. Proceed past the warning to access the application.*

## <img src="./img/favicon.ico" width=30 height=30 style="vertical-align: middle"> PCMod versions execution

### ✅ Latest Version

Stable release of PCMod:
```
docker compose -f oci://jaimeeg5/pcmod-compose:latest up
```

### 🧪 Developing Version 

Includes the most recent changes to PCMod:
```
docker compose -f oci://jaimeeg5/pcmod-compose:dev up
```

### 🏷️ Specific Version

Runs the version matching the specified tag:
```
docker compose -f oci://jaimeeg5/pcmod-compose:[version] up
```
Example using version 0.1:
```
docker compose -f oci://jaimeeg5/pcmod-compose:0.1 up
```

## 🌐 Deployment on a Remote Server

To run PCMod on a remote server, first download and install Docker as explained above.

Then execute the Docker Hub command corresponding the version you want to use.

Finally, access the application at the following URL:  `https://<server-ip>/`.