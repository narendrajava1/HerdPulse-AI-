mock_provider "aws" {
  mock_data "aws_availability_zones" {
    defaults = {
      names = ["ap-south-1a", "ap-south-1b", "ap-south-1c"]
    }
  }
}

run "three_az_network" {
  command = plan

  variables {
    project_name = "herdpulse"
    environment  = "dev"
  }

  assert {
    condition     = length(aws_subnet.public) == 3 && length(aws_subnet.private) == 3
    error_message = "The network must create three public and three private subnets."
  }

  assert {
    condition     = aws_vpc.this.enable_dns_support && aws_vpc.this.enable_dns_hostnames
    error_message = "The VPC must enable DNS support and hostnames."
  }

  assert {
    condition     = length(aws_nat_gateway.this) == 1
    error_message = "A NAT gateway is required by default for private-subnet access."
  }
}
