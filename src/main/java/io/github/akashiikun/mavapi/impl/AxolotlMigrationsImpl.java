// Copyright (c) 2025 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl;

import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AxolotlMigrationsImpl {
	public static final Map<Identifier, Identifier> namesToMigrate = new HashMap<>();
	// Only the parse is cached. V1AxolotlMigrations.register can add entries to namesToMigrate at any
	// time, so caching the migration result would go stale; the parse does not depend on the map.
	// ConcurrentHashMap because the read fallback made this map writable from the client render path
	// (model resolver, tooltip) as well as the datafixer, so two threads can computeIfAbsent at once.
	// It is still unbounded: every distinct NBT string seen lives for the process lifetime.
	private static final Map<String, Identifier> parsedNames = new ConcurrentHashMap<>();

	public static Identifier migrateIdentifier(String oldName) {
		Identifier parsed = parsedNames.computeIfAbsent(oldName, Identifier::parse);
		return namesToMigrate.getOrDefault(parsed, parsed);
	}

	public static String migrateName(String oldName) {
		return migrateIdentifier(oldName).toString();
	}
}
