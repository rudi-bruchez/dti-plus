package com.babaluga.dtiplus.validation;

import java.util.List;

public interface Rule {
    List<Finding> validate(Object model);
}
