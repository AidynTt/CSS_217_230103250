package week14_practice.StructuralPatternsLab.task08;

interface WeatherDisplay {
    double getTemperatureCelsius();
    double getWindSpeedKmh();
}

class FahrenheitWeatherStation {

    public double getTemperatureFahrenheit() {
        return 77.0;
    }

    public double getWindSpeedMph() {
        return 20.0;
    }
}

class LegacySensorAdapter implements WeatherDisplay {
    private final FahrenheitWeatherStation station;

    public LegacySensorAdapter(FahrenheitWeatherStation station) {
        this.station = station;
    }

    public double getTemperatureCelsius() {
        return (station.getTemperatureFahrenheit() - 32) * 5.0 / 9.0;
    }

    public double getWindSpeedKmh() {
        return station.getWindSpeedMph() * 1.609344;
    }
}

class WeatherDashboard {

    public void displayWeather(WeatherDisplay weather) {
        System.out.println("=== Modern Weather Dashboard ===");

        System.out.printf(
            "Temperature: %.2f C%n",
            weather.getTemperatureCelsius()
        );

        System.out.printf(
            "Wind speed: %.2f km/h%n",
            weather.getWindSpeedKmh()
        );
    }
}

public class Main {
    public static void main(String[] args) {

        FahrenheitWeatherStation legacyStation =
            new FahrenheitWeatherStation();

        System.out.println("=== Legacy Weather Station ===");

        System.out.println(
            "Temperature: " +
            legacyStation.getTemperatureFahrenheit() + " F"
        );

        System.out.println(
            "Wind speed: " +
            legacyStation.getWindSpeedMph() + " mph"
        );

        System.out.println();

        WeatherDisplay adapter =
            new LegacySensorAdapter(legacyStation);

        WeatherDashboard dashboard = new WeatherDashboard();

        dashboard.displayWeather(adapter);
    }
}