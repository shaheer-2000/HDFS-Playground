# Dockerfile

# Use the existing image as the base
FROM apache/hadoop:3

# Run as root
USER root

# --- START OF YUM MIRROR FIX ---
# This block replaces the defunct mirrorlist with the CentOS Vault URL 
# in all repository files, which is necessary for older CentOS versions to use yum.
RUN echo "Running YUM Mirror Fix..." && \
    # 1. Comment out all 'mirrorlist' lines
    sed -i 's/^mirrorlist/#mirrorlist/g' /etc/yum.repos.d/CentOS-*.repo && \
    # 2. Uncomment 'baseurl' lines AND point them to the CentOS Vault
    sed -i 's|^#baseurl=http://mirror.centos.org|baseurl=http://vault.centos.org|g' /etc/yum.repos.d/CentOS-*.repo && \
    echo "YUM Mirror Fix complete."
# --- END OF YUM MIRROR FIX ---

# Install the OpenJDK 8 Development package using yum
# -y confirms the installation
# java-1.8.0-openjdk-devel is the standard package name for JDK 8 (devel) on CentOS/RHEL systems
RUN yum update -y && \
    yum install -y java-1.8.0-openjdk-devel && \
    yum clean all
