package com.cse.sportsclub.service;

import com.cse.sportsclub.exception.PersistenceException;
import com.cse.sportsclub.model.Coach;
import com.cse.sportsclub.model.Enrollment;
import com.cse.sportsclub.model.FitnessClass;
import com.cse.sportsclub.model.IndividualSport;
import com.cse.sportsclub.model.Member;
import com.cse.sportsclub.model.MemberStatus;
import com.cse.sportsclub.model.PaymentMethod;
import com.cse.sportsclub.model.Role;
import com.cse.sportsclub.model.TeamSport;
import com.cse.sportsclub.model.User;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Stores the whole club in one file using Java object serialization.
 * No external database is required, which keeps the demo single-click.
 */
public class PersistenceService {

    private final Path dataFile;

    public PersistenceService(Path dataFile) {
        this.dataFile = dataFile;
    }

    public static PersistenceService defaultStore() {
        return new PersistenceService(Path.of("data", "club.dat"));
    }

    public Path getDataFile() {
        return dataFile;
    }

    /**
     * Reads the club from disk, or returns a freshly seeded club on first run.
     *
     * @throws PersistenceException when the file exists but cannot be read
     */
    public ClubManager load() throws PersistenceException {
        if (!Files.exists(dataFile)) {
            ClubManager fresh = SeedData.createDemoClub();
            save(fresh);
            return fresh;
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(dataFile))) {
            Object read = in.readObject();
            if (!(read instanceof ClubManager manager)) {
                throw new PersistenceException("The data file has an unexpected format.", null);
            }
            return manager;
        } catch (IOException | ClassNotFoundException ex) {
            throw new PersistenceException("Could not read " + dataFile.toAbsolutePath(), ex);
        }
    }

    /** @throws PersistenceException when the folder or the file cannot be written */
    public void save(ClubManager manager) throws PersistenceException {
        try {
            Path parent = dataFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(dataFile))) {
                out.writeObject(manager);
            }
        } catch (IOException ex) {
            throw new PersistenceException("Could not save data to " + dataFile.toAbsolutePath(), ex);
        }
    }
}
