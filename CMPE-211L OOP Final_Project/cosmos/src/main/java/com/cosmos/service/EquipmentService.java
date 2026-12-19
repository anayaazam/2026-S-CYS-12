package com.cosmos.service;

import com.cosmos.model.*;
import java.util.ArrayList;
import java.util.List;

/** Module 4: judges a telescope + eyepiece + mount setup. */
public class EquipmentService {
    public List<CompatibilityResult> checkSetup(Telescope t, Eyepiece e, Mount m) {
        List<CompatibilityResult> out = new ArrayList<>();
        if (t == null) { out.add(new CompatibilityResult(false, "Pick a telescope first.")); return out; }
        if (e != null) out.add(e.checkWith(t));
        if (m != null) out.add(m.checkWith(t));
        if (out.isEmpty()) out.add(new CompatibilityResult(true, "Pick an eyepiece and/or a mount to check."));
        return out;
    }
}
