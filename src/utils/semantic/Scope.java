package utils.semantic;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Scope {
	private String name;
	private volatile boolean alive;
	private ReentrantReadWriteLock lock;
	private static final ConcurrentHashMap<String, Scope> scopeHandler = new ConcurrentHashMap<>();

	private Scope(String name) {
		lock = new ReentrantReadWriteLock(true);
		this.name = name;
	}

	public static synchronized Scope getScope(String name) {
		return scopeHandler.computeIfAbsent(name, k -> new Scope(name));
	}

	public static synchronized boolean scopeExist(String name) {
		return scopeHandler.containsKey(name);
	}

	/**
	 * Abre este alcance.
	 */
	public void open() {
		lock.writeLock().lock();
		alive = true;
		lock.writeLock().unlock();
	}

	/**
	 * Cierra el alcance actual.
	 */
	public void close() {
		lock.writeLock().lock();
		alive = false;
		lock.writeLock().unlock();
	}

	/**
	 * Comprueba si el alcance actual está abierto.
	 * 
	 * @return {@code true} si el alcance está abierto y {@code false} si está
	 *         cerrado
	 */
	public boolean isAlive() {
		lock.readLock().lock();
		boolean res = alive;
		lock.readLock().unlock();
		return res;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == this)
			return true;
		if (obj instanceof Scope) {
			Scope s = (Scope) obj;
			return s.name.equals(this.name);
		}
		return false;
	}
}
