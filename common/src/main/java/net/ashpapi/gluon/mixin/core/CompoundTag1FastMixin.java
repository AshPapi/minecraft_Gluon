package net.ashpapi.gluon.mixin.core;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.io.DataInput;
import java.io.IOException;
import net.ashpapi.gluon.platform.GluonRuntimeHooks;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagType;
import net.minecraft.nbt.TagTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "net.minecraft.nbt.CompoundTag$1", priority = 1500)
public abstract class CompoundTag1FastMixin {

    @WrapMethod(method = "loadCompound")
    private static CompoundTag gluon$fastLoadCompound(
            DataInput input,
            NbtAccounter accounter,
            Operation<CompoundTag> original
    ) throws IOException {
        accounter.accountBytes(48L);
        CompoundTag compound = new CompoundTag();
        GluonRuntimeHooks hooks = GluonRuntimeHooks.INSTANCE;
        byte type;
        while ((type = hooks.readNamedTagType(input, accounter)) != 0) {
            String key = hooks.readCompoundTagKey(input, accounter);
            Tag value = gluon$readNamedTagData(TagTypes.getType(type), key, input, accounter);
            if (compound.put(key, value) == null) {
                accounter.accountBytes(36L);
            }
        }
        return compound;
    }

    @Unique
    private static Tag gluon$readNamedTagData(
            TagType<?> type,
            String key,
            DataInput input,
            NbtAccounter accounter
    ) {
        try {
            return type.load(input, accounter);
        } catch (IOException e) {
            CrashReport report = CrashReport.forThrowable(e, "Loading NBT data");
            CrashReportCategory category = report.addCategory("NBT Tag");
            category.setDetail("Tag name", key);
            category.setDetail("Tag type", type.getName());
            throw new ReportedNbtException(report);
        }
    }
}
