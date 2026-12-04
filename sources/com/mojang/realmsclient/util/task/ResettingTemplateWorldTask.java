package com.mojang.realmsclient.util.task;

import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.exception.RealmsServiceException;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/task/ResettingTemplateWorldTask.class */
public class ResettingTemplateWorldTask extends ResettingWorldTask {
    private final WorldTemplate template;

    public ResettingTemplateWorldTask(final WorldTemplate template, final long serverId, final Component title, final Runnable callback) {
        super(serverId, title, callback);
        this.template = template;
    }

    @Override // com.mojang.realmsclient.util.task.ResettingWorldTask
    protected void sendResetRequest(final RealmsClient client, final long serverId) throws RealmsServiceException {
        client.resetWorldWithTemplate(serverId, this.template.id());
    }
}
