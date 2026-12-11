
package dto;

import com.datachannel.enums.Role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
public class ApiDtos {

	public record CreateUserRequest(
	        @NotBlank(message = "Name is required")
	        String name,

	        @NotNull(message = "Role is required")
	        Role role
	) {}

    public record UserResponse(
            String userId,
            String name,
            Set<Role> roles
    ) {}

    public record CreateChannelRequest(
            String adminUserId,
            String channelName
    ) {}

    public record ChannelResponse(
            String channelId,
            String channelName
    ) {}

    public record AssignPermissionRequest(
            String adminUserId,
            String userId
    ) {}

    public record PublishRequest(
            String publisherId,
            Map<String, String> metadata,
            String data
    ) {}

    public record PublicationResponse(
            String publicationId,
            String channelId,
            String publisherId,
            Map<String, String> metadata,
            String status,
            LocalDateTime publishedAt
    ) {}

    public record DownloadResponse(
            String publicationId,
            Map<String, String> metadata,
            String data
    ) {}

}
