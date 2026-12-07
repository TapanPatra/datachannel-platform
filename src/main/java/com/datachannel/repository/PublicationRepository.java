package com.datachannel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.datachannel.model.Publication;

public interface PublicationRepository
        extends JpaRepository<Publication, String> {

    Page<Publication> findByChannel_ChannelId(
            String channelId, Pageable pageable);
}