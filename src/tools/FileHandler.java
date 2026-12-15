package tools;

import models.Car;
import models.Insurance;

import java.io.*;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;

public class FileHandler {

    public static final String CAR_FILE = "carsInfo.dat";
    public static final String INSURANCE_FILE = "insurancesInfor.dat";
    private static final String TEMP_SUFFIX = ".tmp";

    // ── SAVE ─────────────────────────────────────────────────────────────────
    public boolean saveCars(List<Car> cars) {
        return saveToFile(cars, CAR_FILE);
    }

    public boolean saveInsurances(List<Insurance> insurances) {
        return saveToFile(insurances, INSURANCE_FILE);
    }

    /**
     * Generic save — giữ nguyên tư duy từ FileUtils cũ, fix thêm: ATOMIC_MOVE
     * fallback + cleanup .tmp khi rename fail.
     */
    private <T> boolean saveToFile(Collection<T> data, String fileName) {
        File targetFile = new File(fileName);
        File tempFile = new File(fileName + TEMP_SUFFIX);

        // Bước 1: Ghi vào .tmp
        try ( ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(tempFile))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.err.println(">>> [!] SAVE FAILED — Could not write temp file: " + e.getMessage());
            if (tempFile.exists()) {
                tempFile.delete();
            }
            return false;
        }

        // Bước 2: Atomic rename .tmp → .dat
        try {
            Files.move(tempFile.toPath(), targetFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            System.out.println(">>> [OK] Saved (atomic) " + data.size() + " record(s) → " + fileName);
            return true;
            /*GIẢI THÍCH CƠ CHẾ của ATOMIC:
            ĐÂY LÀ KĨ THUẨT ATOMIC WRITING REPLACEMENT - Ghi tạm ở một file.tmp sau đó chuyển .tmp sang .dat (targetFile
            Cơ chế: Đầu tiên là nó sẽ ghi dữ liệu hiện tại sang file.dat.tmp tạm thời sau đó 
            ==> Sau đó, cố gắng đổi tên file.tmp sang file.dat
            Điều này sẽ được đẩy sang công việc của HĐH và File System để cho việc chuyển đổi này chỉ trong một bước.*/
        } catch (AtomicMoveNotSupportedException ex) {
            // Fallback: ATOMIC_MOVE không support trên platform/filesystem này
            try {
                Files.move(tempFile.toPath(), targetFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
                System.out.println(">>> [OK] Saved (non-atomic fallback) " + data.size()
                        + " record(s) → " + fileName);
                return true;
            } catch (IOException e) {
                System.err.println(">>> [!] SAVE FAILED — Rename failed (fallback): " + e.getMessage());
            }

        } catch (IOException e) {
            System.err.println(">>> [!] SAVE FAILED — Rename failed: " + e.getMessage());
        }

        // Rename fail → cleanup .tmp còn sót
        if (tempFile.exists()) {
            tempFile.delete();
        }
        return false;
    }

    // ── LOAD ─────────────────────────────────────────────────────────────────
    /**
     * Load carInfo.dat → rebuild Map<licensePlate, Car>. Key được extract từ
     * car.getLicensePlate() — đúng với yêu cầu "phân Id thành key".
     */
    public Optional<Map<String, Car>> loadCars() {
        Optional<List<Car>> loaded = loadFromFile(CAR_FILE);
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
        Optional<List<Insurance>> loaded = loadFromFile(INSURANCE_FILE);
        if (!loaded.isPresent()) {
            return Optional.empty();
        }
        Map<String, Insurance> map = new HashMap<>();
        for (Insurance ins : loaded.get()) {
            map.put(ins.getInsuranceId().toUpperCase(), ins);
        }
        return Optional.of(map);
    }

    @SuppressWarnings("unchecked")
    private <T> Optional<List<T>> loadFromFile(String fileName) {
        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println(">>> [INFO] " + fileName + " not found. Starting with empty data.");
            return Optional.of(new ArrayList<>());
        }

        try ( ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return Optional.of((List<T>) ois.readObject());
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

