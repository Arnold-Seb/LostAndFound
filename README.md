# Lost and Found Map Mobile Application

The Lost and Found Map Mobile Application is an Android application developed using Kotlin, SQLite, Google Maps SDK, and Android Location Services. The purpose of the app is to help users report lost or found items and manage those posts in a simple and organised way while also providing geo-location and map-based functionality.

Users can create adverts by entering item details such as item name, phone number, description, date, category, location, and an image of the item. The app also allows users to retrieve their current location using GPS and automatically save the latitude and longitude coordinates of each advert.

All adverts are stored locally using an SQLite database and include a timestamp so users can identify recently added items. The application integrates Google Maps functionality to display all saved lost or found items as markers on a map. Users can also search locations directly on the map and open the exact saved location of an advert through Google Maps.

The application includes category filtering, allowing users to search and view specific item categories such as Electronics, Pets, Wallets, Keys, Documents, and Other. Users can open a saved advert to view full details, including location coordinates, uploaded images, and map navigation support.

The application was developed in Android Studio using Kotlin, XML layouts, SQLite database functionality, Google Maps SDK, and Android Location APIs.

---

## Features

- Create lost or found item adverts
- Store advert details using SQLite database
- Upload an image for each advert
- Get current location using GPS
- Save latitude and longitude coordinates
- Display all saved items on Google Maps
- Show map markers for lost or found items
- Search locations directly on the map
- Open advert location in Google Maps
- Filter adverts by category
- Display date and timestamp for each advert
- View full advert details
- Remove adverts after items are returned

---

## Categories

- Electronics
- Pets
- Wallets
- Keys
- Documents
- Other

---

## Technologies Used

- Kotlin
- Android Studio
- SQLite
- XML Layouts
- Google Maps SDK
- Android Location Services
- Google Play Services

---

## Screens

1. Home Screen
2. Create Advert Screen
3. Lost and Found Item List Screen
4. Advert Detail Screen
5. Google Maps Screen
6. Search Location Screen

---

## Database Information

The SQLite database stores the following information:

- Post Type
- Name
- Phone Number
- Description
- Date Lost/Found
- Location
- Latitude
- Longitude
- Category
- Image URI
- Timestamp

---

## Map and Geo Features

The application integrates Google Maps and Android location services to improve the lost and found process.

Users can:
- retrieve their current location,
- save item coordinates,
- display saved items as map markers,
- search locations directly on the map,
- and open saved item locations in Google Maps.

These geo features help users quickly identify nearby lost or found items and improve the overall usability of the application.

---