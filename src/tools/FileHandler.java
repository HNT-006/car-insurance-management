package tools;

import models.Car;
import models.Insurance;

import java.io.*;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileHandler {

    public static final String CAR_FILE = "carsInfo.dat";
    public static final String INSURANCE_FILE = "insurancesInfor.dat";
    private static final String TEMP_SUFFIX = ".tmp";

    // ── SAVE ─────────────────────────────────────────────────────────────────
    public boolean saveAll(List<Car> cars, List<Insurance> insurances) {
        boolean written = writeTemp(cars, CAR_FILE) && writeTemp(insurances, INSURANCE_FILE);
        if (!written) {
            deleteTemp(CAR_FILE);
            deleteTemp(INSURANCE_FILE);
            return false;
        }

        boolean committed = commitTemp(CAR_FILE) && commitTemp(INSURANCE_FILE);
        if (!committed) {
            deleteTemp(CAR_FILE);
            deleteTemp(INSURANCE_FILE);
            return false;
        }
        return true;
    }

    private boolean writeTemp(Collection<?> data, String fileName) {
        File tempFile = new File(fileName + TEMP_SUFFIX);
        try ( ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tempFile))) {
            oos.writeObject(data);
            return true;
        } catch (IOException e) {
            System.err.println(">>> [!] SAVE FAILED — Could not write temp file for " + fileName + ": " + e.getMessage());
            return false;
        }
    }

    private boolean commitTemp(String fileName) {
        Path temp = Paths.get(fileName + TEMP_SUFFIX);
        Path target = Paths.get(fileName);
        try {
            try {
                Files.move(temp, target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            System.err.println(">>> [!] SAVE FAILED — Rename failed for " + fileName + ": " + e.getMessage());
            return false;
        }
    }

    private void deleteTemp(String fileName) {
        new File(fileName + TEMP_SUFFIX).delete();
    }

    // ── LOAD ─────────────────────────────────────────────────────────────────
    /**
     * Load carInfo.dat → rebuild Map<licensePlate, Car>. Key được extract từ
     * car.getLicensePlate() — đúng với yêu cầu "phân Id thành key".
     */
    public Optional<Map<String, Car>> loadCars() {
        Optional<List<Car>> loaded = loadFromFile(CAR_FILE, Car.class);
        if (!loaded.isPresent()) {
            return Optional.empty();
        }
        Map<String, Car> map = new HashMap<>();
        for (Car car : loaded.get()) {
            map.put(car.getLicensePlate().toUpperCase(), car);
        }
        return Optional.of(map);
    }

    public Optional<Map<String, Insurance>> loadInsurances() {
        Optional<List<Insurance>> loaded = loadFromFile(INSURANCE_FILE, Insurance.class);
        if (!loaded.isPresent()) {
            return Optional.empty();
        }
        Map<String, Insurance> map = new HashMap<>();
        for (Insurance ins : loaded.get()) {
            map.put(ins.getInsuranceId().toUpperCase(), ins);
        }
        return Optional.of(map);
    }

    private <T> Optional<List<T>> loadFromFile(String fileName, Class<T> type) {
        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println(">>> [INFO] " + fileName + " not found. Starting with empty data.");
            return Optional.of(new ArrayList<>());
        }

        try ( ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<?> raw = (List<?>) ois.readObject();
            List<T> result = new ArrayList<>(raw.size());
            for (Object item : raw) {
                result.add(type.cast(item));
            }
            return Optional.of(result);
        } catch (EOFException e) {
            System.err.println(">>> [!] LOAD FAILED — File empty or corrupted: " + fileName);
        } catch (ClassNotFoundException | ClassCastException e) {
            System.err.println(">>> [!] LOAD FAILED — Incompatible class version: " + e.getMessage());
        } catch (IOException e) {
            System.err.println(">>> [!] LOAD FAILED [" + fileName + "]: " + e.getMessage());
        }

        return Optional.empty();
    }
}

