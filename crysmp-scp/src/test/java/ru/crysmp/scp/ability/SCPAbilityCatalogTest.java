package ru.crysmp.scp.ability;
import org.junit.jupiter.api.Test;
import ru.crysmp.scp.scp.SCPType;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;
class SCPAbilityCatalogTest {
 @Test void rareClassesReceiveLargerLoadouts(){
  assertEquals(1,SCPAbilityCatalog.count(SCPType.SCP_049_2));
  assertEquals(3,SCPAbilityCatalog.count(SCPType.SCP_173));
  assertEquals(4,SCPAbilityCatalog.count(SCPType.SCP_096));
  assertEquals(5,SCPAbilityCatalog.count(SCPType.SCP_106));
  assertEquals(6,SCPAbilityCatalog.count(SCPType.SCP_682));
  assertEquals(8,SCPAbilityCatalog.count(SCPType.SCP_001_CLEF));
 }
 @Test void allAbilityIdsHaveUniqueCustomModelData(){
  assertEquals(57,SCPAbilityCatalog.allAbilityIds().size());
  assertEquals(57,new HashSet<>(SCPAbilityCatalog.allAbilityIds()).size());
  assertTrue(SCPAbilityCatalog.allAbilityIds().stream().allMatch(id->SCPAbilityCatalog.customModelData(id)>=1001));
  assertEquals(1057,SCPAbilityCatalog.customModelData("foundation_contain"));
 }
}
